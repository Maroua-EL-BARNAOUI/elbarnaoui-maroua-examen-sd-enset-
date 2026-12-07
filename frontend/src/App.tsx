import { useEffect, useState } from 'react';
import { Beneficiaries } from './Beneficiaries';
import { ChatWidget } from './ChatWidget';
import { Transfers } from './Transfers';
import { initializeAuth, keycloak } from './auth';

export function App() {
  const [page, setPage] = useState<'beneficiaries' | 'transfers'>('beneficiaries');
  const [auth, setAuth] = useState<'loading' | 'ready' | 'login' | 'error'>(keycloak ? 'loading' : 'ready');
  const canManage = !keycloak || keycloak.hasRealmRole('ADMIN');

  useEffect(() => {
    if (keycloak) {
      void initializeAuth().then(ok => setAuth(ok ? 'ready' : 'login')).catch(() => setAuth('error'));
    }
  }, []);

  if (auth !== 'ready') {
    return <main>
      <section className="panel">
        <h1>Espace bancaire</h1>
        <p className="empty">{auth === 'loading' ? 'Connexion en cours…' :
          auth === 'error' ? 'Le service de connexion est indisponible.' : 'Connectez-vous pour accéder à vos opérations.'}</p>
        {auth === 'login' && <button type="button"
          onClick={() => void keycloak?.login({ redirectUri: location.origin + '/' })}>Se connecter</button>}
      </section>
    </main>;
  }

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
          {keycloak && <button type="button" className="secondary compact"
            onClick={() => void keycloak?.logout({ redirectUri: location.origin + '/' })}>Se déconnecter</button>}
        </div>
      </header>
      <main>
        {page === 'beneficiaries' ? <Beneficiaries /> : <Transfers canManage={canManage} />}
      </main>
      <ChatWidget />
    </>
  );
}
