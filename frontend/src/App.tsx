import { useState } from 'react';
import { Beneficiaries } from './Beneficiaries';
import { ChatWidget } from './ChatWidget';
import { Transfers } from './Transfers';

export function App() {
  const [page, setPage] = useState<'beneficiaries' | 'transfers'>('beneficiaries');

  return (
    <>
      <header className="site-header">
        <div className="header-inner">
          <span className="brand">Espace bancaire</span>
          <nav aria-label="Navigation principale">
            <button type="button" aria-current={page === 'beneficiaries' ? 'page' : undefined}
              onClick={() => setPage('beneficiaries')}>Bénéficiaires</button>
            <button type="button" aria-current={page === 'transfers' ? 'page' : undefined}
              onClick={() => setPage('transfers')}>Virements</button>
          </nav>
        </div>
      </header>
      <main>
        {page === 'beneficiaries' ? <Beneficiaries /> : <Transfers />}
      </main>
      <ChatWidget />
    </>
  );
}
