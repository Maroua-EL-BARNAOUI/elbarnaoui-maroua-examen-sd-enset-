import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { ApiError, banking, errorMessage, waitForProjection } from './api';
import type { BankEvent, Beneficiary, Transfer, TransferAction, TransferDraft, TransferStatus, TransferType } from './api';

const empty: TransferDraft = { beneficiaryId: '', ribSource: '', montant: '', description: '', type: 'NORMAL' };
const statusLabels: Record<TransferStatus, string> = {
  PENDING: 'En attente', EXECUTED: 'Exécuté', REJECTED: 'Rejeté', CANCELED: 'Annulé',
};
const actions: { name: TransferAction; text: string; target: TransferStatus }[] = [
  { name: 'execute', text: 'Exécuter', target: 'EXECUTED' },
  { name: 'reject', text: 'Rejeter', target: 'REJECTED' },
  { name: 'cancel', text: 'Annuler', target: 'CANCELED' },
];
const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });
const dateFormat = new Intl.DateTimeFormat('fr-MA', { dateStyle: 'medium', timeStyle: 'short' });

export function Transfers({ canManage }: { canManage: boolean }) {
  const [rows, setRows] = useState<Transfer[] | null>(null);
  const [beneficiaries, setBeneficiaries] = useState<Beneficiary[]>([]);
  const [draft, setDraft] = useState<TransferDraft>(empty);
  const [history, setHistory] = useState<{ id: string; events: BankEvent[] } | null>(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState({ text: '', error: false });

  async function refresh(clearError = false) {
    try {
      const [transfers, people] = await Promise.all([banking.transfers(), banking.beneficiaries()]);
      setRows(transfers);
      setBeneficiaries(people);
      if (clearError) setNotice(previous => previous.error ? { text: '', error: false } : previous);
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
      setRows(previous => previous ?? []);
    }
  }

  useEffect(() => { void refresh(); }, []);

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    try {
      const { id } = await banking.createTransfer(draft);
      await waitForProjection(async () => Boolean(await banking.transfer(id)));
      setDraft(empty);
      setNotice({ text: 'Virement enregistré.', error: false });
      await refresh();
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
    } finally {
      setBusy(false);
    }
  }

  async function showHistory(id: string) {
    try {
      setHistory({ id, events: await banking.transferEvents(id) });
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
    }
  }

  async function changeState(id: string, action: TransferAction, target: TransferStatus) {
    setBusy(true);
    try {
      await banking.actOnTransfer(id, action);
      await waitForProjection(async () => (await banking.transfer(id)).etat === target);
      setNotice({ text: 'État du virement mis à jour.', error: false });
      await refresh();
      if (history?.id === id) await showHistory(id);
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) await refresh();
      setNotice({ text: errorMessage(error), error: true });
    } finally {
      setBusy(false);
    }
  }

  function beneficiaryName(id: string) {
    const person = beneficiaries.find(candidate => candidate.id === id);
    return person ? person.prenom + ' ' + person.nom : id;
  }

  return (
    <section aria-labelledby="transfers-title">
      <div className="page-heading">
        <div><h1 id="transfers-title">Virements</h1><p>Créez un virement et suivez son traitement.</p></div>
        <button type="button" className="secondary" disabled={busy} onClick={() => void refresh(true)}>Actualiser</button>
      </div>
      {notice.text && <p className={notice.error ? 'notice error' : 'notice'} role={notice.error ? 'alert' : 'status'}>
        {notice.text}
      </p>}
      <div className="content-grid">
        <section className="panel" aria-labelledby="transfer-list-title">
          <h2 id="transfer-list-title">Mes virements {rows && <span className="count">{rows.length}</span>}</h2>
          {!rows ? <p className="empty">Chargement…</p> : rows.length === 0 ? <p className="empty">Aucun virement.</p> :
            <div className="table-wrap">
              <table>
                <thead><tr><th>Bénéficiaire</th><th>Montant</th><th>État</th><th>Actions</th></tr></thead>
                <tbody>{rows.map(item => (
                  <tr key={item.id}>
                    <td data-label="Bénéficiaire">
                      <strong>{beneficiaryName(item.beneficiaryId)}</strong>
                      <span className="cell-detail">{dateFormat.format(new Date(item.date))}</span>
                      <span className="cell-detail">{item.type === 'INSTANTANE' ? 'Instantané' : 'Normal'}</span>
                    </td>
                    <td data-label="Montant" className="amount">{currency.format(item.montant)}</td>
                    <td data-label="État"><span className={'status ' + item.etat.toLowerCase()}>{statusLabels[item.etat]}</span></td>
                    <td data-label="Actions"><div className="row-actions">
                      {actions.map(action => <button key={action.name} type="button" className="secondary compact"
                        disabled={busy || item.etat !== 'PENDING' || (action.name !== 'cancel' && !canManage)}
                        onClick={() => void changeState(item.id, action.name, action.target)}>{action.text}</button>)}
                      <button type="button" className="secondary compact" onClick={() => void showHistory(item.id)}>Historique</button>
                    </div></td>
                  </tr>))}
                </tbody>
              </table>
            </div>}
        </section>
        <section className="panel" aria-labelledby="transfer-form-title">
          <h2 id="transfer-form-title">Nouveau virement</h2>
          <form onSubmit={event => void save(event)}>
            <label>Bénéficiaire<select required value={draft.beneficiaryId}
              onChange={event => setDraft({ ...draft, beneficiaryId: event.target.value })}>
              <option value="">Sélectionner</option>
              {beneficiaries.map(person => <option key={person.id} value={person.id}>{person.prenom} {person.nom}</option>)}
            </select></label>
            {!beneficiaries.length && <p className="field-help">Ajoutez d’abord un bénéficiaire.</p>}
            <label>RIB du compte source<input required inputMode="numeric" pattern="[0-9]{24}" maxLength={24}
              title="24 chiffres" value={draft.ribSource}
              onChange={event => setDraft({ ...draft, ribSource: event.target.value })} /></label>
            <label>Montant (DH)<input required type="number" step="any" inputMode="decimal" value={draft.montant}
              onChange={event => setDraft({ ...draft, montant: event.target.value })} /></label>
            <label>Description<textarea rows={2} value={draft.description}
              onChange={event => setDraft({ ...draft, description: event.target.value })} /></label>
            <label>Type<select value={draft.type}
              onChange={event => setDraft({ ...draft, type: event.target.value as TransferType })}>
              <option value="NORMAL">Normal</option><option value="INSTANTANE">Instantané</option>
            </select></label>
            <button type="submit" disabled={busy || !beneficiaries.length}>{busy ? 'En cours…' : 'Créer le virement'}</button>
          </form>
        </section>
      </div>
      {history && <section className="panel history" aria-labelledby="history-title">
        <div className="section-heading">
          <div><h2 id="history-title">Historique du virement</h2><p className="rib">{history.id}</p></div>
          <button type="button" className="secondary" onClick={() => setHistory(null)}>Fermer</button>
        </div>
        <ol className="event-list">{history.events.map(event => <li key={event.sequence}>
          <div><strong>{event.type}</strong><time dateTime={event.timestamp}>{dateFormat.format(new Date(event.timestamp))}</time></div>
          <details><summary>Contenu</summary><pre>{JSON.stringify(event.data, null, 2)}</pre></details>
        </li>)}</ol>
      </section>}
    </section>
  );
}
