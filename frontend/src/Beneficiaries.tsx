import { useEffect, useState } from 'react';
import type { FormEvent } from 'react';
import { banking, errorMessage, waitForProjection } from './api';
import type { Beneficiary, BeneficiaryDraft, PersonType } from './api';

const empty: BeneficiaryDraft = { nom: '', prenom: '', rib: '', typePersonne: 'PHYSIQUE' };

export function Beneficiaries() {
  const [rows, setRows] = useState<Beneficiary[] | null>(null);
  const [draft, setDraft] = useState<BeneficiaryDraft>(empty);
  const [edited, setEdited] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState({ text: '', error: false });

  async function refresh(clearError = false) {
    try {
      setRows(await banking.beneficiaries());
      if (clearError) setNotice(previous => previous.error ? { text: '', error: false } : previous);
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
      setRows(previous => previous ?? []);
    }
  }

  useEffect(() => { void refresh(); }, []);

  function reset() {
    setEdited(null);
    setDraft(empty);
  }

  function edit(item: Beneficiary) {
    setEdited(item.id);
    setDraft({ nom: item.nom, prenom: item.prenom, rib: item.rib, typePersonne: item.typePersonne });
  }

  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setNotice({ text: '', error: false });
    try {
      const payload = { ...draft, nom: draft.nom.trim(), prenom: draft.prenom.trim() };
      if (edited) {
        await banking.updateBeneficiary(edited, payload);
        await waitForProjection(async () => {
          const item = await banking.beneficiary(edited);
          return item.nom === payload.nom && item.prenom === payload.prenom &&
            item.rib === payload.rib && item.typePersonne === payload.typePersonne;
        });
      } else {
        const { id } = await banking.createBeneficiary(payload);
        await waitForProjection(async () => Boolean(await banking.beneficiary(id)));
      }
      setNotice({ text: edited ? 'Bénéficiaire modifié.' : 'Bénéficiaire ajouté.', error: false });
      reset();
      await refresh();
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
    } finally {
      setBusy(false);
    }
  }

  async function remove(item: Beneficiary) {
    if (!window.confirm('Supprimer ' + item.prenom + ' ' + item.nom + ' ?')) return;
    setBusy(true);
    try {
      await banking.deleteBeneficiary(item.id);
      await waitForProjection(async () => !(await banking.beneficiaries()).some(row => row.id === item.id));
      if (edited === item.id) reset();
      setNotice({ text: 'Bénéficiaire supprimé.', error: false });
      await refresh();
    } catch (error) {
      setNotice({ text: errorMessage(error), error: true });
    } finally {
      setBusy(false);
    }
  }

  return (
    <section aria-labelledby="beneficiaries-title">
      <div className="page-heading">
        <div>
          <h1 id="beneficiaries-title">Bénéficiaires</h1>
          <p>Gérez les destinataires de vos virements.</p>
        </div>
        <button type="button" className="secondary" disabled={busy} onClick={() => void refresh(true)}>Actualiser</button>
      </div>
      {notice.text && <p className={notice.error ? 'notice error' : 'notice'} role={notice.error ? 'alert' : 'status'}>
        {notice.text}
      </p>}
      <div className="content-grid">
        <section className="panel" aria-labelledby="list-title">
          <h2 id="list-title">Mes bénéficiaires {rows && <span className="count">{rows.length}</span>}</h2>
          {!rows ? <p className="empty">Chargement…</p> : rows.length === 0 ? <p className="empty">Aucun bénéficiaire.</p> :
            <div className="table-wrap">
              <table>
                <thead><tr><th>Nom</th><th>RIB</th><th>Type</th><th>Actions</th></tr></thead>
                <tbody>{rows.map(item => (
                  <tr key={item.id}>
                    <td data-label="Nom"><strong>{item.prenom} {item.nom}</strong></td>
                    <td data-label="RIB" className="rib">{item.rib}</td>
                    <td data-label="Type">{item.typePersonne === 'PHYSIQUE' ? 'Physique' : 'Morale'}</td>
                    <td data-label="Actions"><div className="row-actions">
                      <button className="secondary compact" type="button" disabled={busy} onClick={() => edit(item)}>Modifier</button>
                      <button className="danger compact" type="button" disabled={busy} onClick={() => void remove(item)}>Supprimer</button>
                    </div></td>
                  </tr>))}
                </tbody>
              </table>
            </div>}
        </section>
        <section className="panel" aria-labelledby="beneficiary-form-title">
          <h2 id="beneficiary-form-title">{edited ? 'Modifier le bénéficiaire' : 'Ajouter un bénéficiaire'}</h2>
          <form onSubmit={event => void save(event)}>
            <label>Nom<input required value={draft.nom}
              onChange={event => setDraft({ ...draft, nom: event.target.value })} /></label>
            <label>Prénom<input required value={draft.prenom}
              onChange={event => setDraft({ ...draft, prenom: event.target.value })} /></label>
            <label>RIB marocain<input required inputMode="numeric" pattern="[0-9]{24}" maxLength={24}
              title="24 chiffres" value={draft.rib}
              onChange={event => setDraft({ ...draft, rib: event.target.value })} /></label>
            <label>Type de personne<select value={draft.typePersonne}
              onChange={event => setDraft({ ...draft, typePersonne: event.target.value as PersonType })}>
              <option value="PHYSIQUE">Personne physique</option>
              <option value="MORALE">Personne morale</option>
            </select></label>
            <div className="row-actions">
              <button type="submit" disabled={busy}>{busy ? 'En cours…' : edited ? 'Enregistrer' : 'Ajouter'}</button>
              {edited && <button type="button" className="secondary" disabled={busy} onClick={reset}>Annuler</button>}
            </div>
          </form>
        </section>
      </div>
    </section>
  );
}
