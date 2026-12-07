import { useEffect, useRef, useState } from 'react';
import type { FormEvent } from 'react';
import { api, errorMessage } from './api';

type Message = { role: 'user' | 'assistant'; text: string };
type ChatReply = { conversationId: string; reply: string };

export function ChatWidget() {
  const [open, setOpen] = useState(false);
  const [text, setText] = useState('');
  const [conversationId, setConversationId] = useState<string | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [pending, setPending] = useState(false);
  const [error, setError] = useState('');
  const transcript = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const element = transcript.current;
    if (element) element.scrollTop = element.scrollHeight;
  }, [messages, pending, open]);

  function reset() {
    setConversationId(null);
    setMessages([]);
    setText('');
    setError('');
  }

  async function send(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const question = text.trim();
    if (!question || pending) return;

    setPending(true);
    setError('');
    setText('');
    setMessages(previous => [...previous, { role: 'user', text: question }]);

    try {
      const result = await api<ChatReply>('/api/chat', {
        method: 'POST',
        body: JSON.stringify({ conversationId, message: question }),
      });
      setConversationId(result.conversationId);
      setMessages(previous => [...previous, { role: 'assistant', text: result.reply }]);
    } catch (failure) {
      setError(errorMessage(failure));
      setText(question);
      setMessages(previous => previous.slice(0, -1));
    } finally {
      setPending(false);
    }
  }

  return (
    <aside className="chat-widget" aria-label="Assistant bancaire">
      {open && (
        <section className="chat-panel" id="chat-panel" aria-labelledby="chat-title">
          <div className="chat-header">
            <div>
              <h2 id="chat-title">Assistant bancaire</h2>
              <p>Consultation des bénéficiaires et des virements</p>
            </div>
            <button type="button" className="secondary compact" onClick={() => setOpen(false)}>Fermer</button>
          </div>
          <div className="chat-transcript" ref={transcript} role="log" aria-label="Messages de la conversation">
            {messages.length === 0 && <p className="empty">Quels virements sont en attente ?</p>}
            {messages.map((message, index) => <div className={'chat-message ' + message.role} key={index}>
              <strong>{message.role === 'user' ? 'Vous' : 'Assistant'}</strong>
              <p>{message.text}</p>
            </div>)}
            {pending && <p className="chat-progress" role="status">Consultation en cours…</p>}
          </div>
          {error && <p className="notice error" role="alert">{error}</p>}
          <form className="chat-form" onSubmit={event => void send(event)}>
            <label>Votre question
              <textarea value={text} rows={2} required maxLength={2000} disabled={pending}
                onChange={event => setText(event.target.value)} />
            </label>
            <div className="row-actions">
              <button type="submit" disabled={pending || !text.trim()}>Envoyer</button>
              <button type="button" className="secondary" disabled={pending || !messages.length}
                onClick={reset}>Nouvelle conversation</button>
            </div>
          </form>
        </section>
      )}
      <button type="button" className="chat-launcher" aria-expanded={open} aria-controls={open ? 'chat-panel' : undefined}
        onClick={() => setOpen(value => !value)}>{open ? 'Masquer le chat' : 'Ouvrir le chat'}</button>
    </aside>
  );
}
