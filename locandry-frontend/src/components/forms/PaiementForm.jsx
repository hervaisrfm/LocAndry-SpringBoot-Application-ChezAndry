import React, { useState, useEffect } from 'react';
import { FiCalendar, FiCreditCard, FiHash } from 'react-icons/fi';
import { FaMoneyBillWave } from 'react-icons/fa';
import './PaiementForm.css';

const MOIS_NOMS = ['Janvier','Février','Mars','Avril','Mai','Juin','Juillet','Août','Septembre','Octobre','Novembre','Décembre'];

function PaiementForm({ initialData, contratsActifs, onSubmit, onCancel, isLoading }) {
  const today = new Date();
  const [formData, setFormData] = useState({
    contratId: '', mois: today.getMonth() + 1, annee: today.getFullYear(),
    montant: '', datePaiement: today.toISOString().split('T')[0],
    modePaiement: 'Mobile_money', reference: ''
  });
  const [selectedContrat, setSelectedContrat] = useState(null);

  useEffect(() => {
    if (initialData) setFormData({
      contratId:    initialData.contratId    || '',
      mois:         initialData.mois         || today.getMonth() + 1,
      annee:        initialData.annee        || today.getFullYear(),
      montant:      initialData.montant      || '',
      datePaiement: initialData.datePaiement || today.toISOString().split('T')[0],
      modePaiement: initialData.modePaiement || 'Mobile_money',
      reference:    initialData.reference    || '',
    });
  }, [initialData]);

  useEffect(() => {
    if (formData.contratId && contratsActifs) {
      const c = contratsActifs.find(c => c.id === parseInt(formData.contratId));
      setSelectedContrat(c);
      if (c) setFormData(p => ({ ...p, montant: c.montantLoyer }));
    }
  }, [formData.contratId, contratsActifs]);

  const handleChange = (e) => setFormData(p => ({ ...p, [e.target.name]: e.target.value }));
  const handleSubmit = (e) => { e.preventDefault(); onSubmit(formData); };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-group">
        <label>Contrat *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiCreditCard size={15} /></span>
          <select className="form-control" name="contratId" value={formData.contratId}
            onChange={handleChange} required disabled={!!initialData}>
            <option value="">Sélectionner un contrat actif</option>
            {contratsActifs.map(c =>
              <option key={c.id} value={c.id}>
                {c.logementNumero} — {c.locatairePrenom} {c.locataireNom} ({c.montantLoyer.toLocaleString()} Ar/mois)
              </option>
            )}
          </select>
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Mois *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <select className="form-control" name="mois" value={formData.mois} onChange={handleChange} required>
              {MOIS_NOMS.map((m, i) => <option key={i+1} value={i+1}>{i+1} — {m}</option>)}
            </select>
          </div>
        </div>
        <div className="form-group">
          <label>Année *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <input className="form-control" type="number" name="annee"
              value={formData.annee} onChange={handleChange} required min="2020" max="2030" />
          </div>
        </div>
      </div>

      <div className="form-group">
        <label>Montant *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FaMoneyBillWave size={15} /></span>
          <input className="form-control" type="number" name="montant"
            value={formData.montant} onChange={handleChange} required placeholder="150000" />
        </div>
        {selectedContrat && (
          <span className="form-hint success">Loyer contractuel : {selectedContrat.montantLoyer.toLocaleString()} Ar</span>
        )}
      </div>

      <div className="form-group">
        <label>Date de paiement *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiCalendar size={15} /></span>
          <input className="form-control" type="date" name="datePaiement"
            value={formData.datePaiement} onChange={handleChange} required />
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Mode de paiement *</label>
          <select className="form-control" name="modePaiement" value={formData.modePaiement} onChange={handleChange} required>
            <option value="Mobile_money">Mobile money</option>
            <option value="Espèce">Espèce</option>
          </select>
        </div>
        <div className="form-group">
          <label>Référence</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiHash size={15} /></span>
            <input className="form-control" type="text" name="reference"
              value={formData.reference} onChange={handleChange} placeholder="N° transaction" />
          </div>
        </div>
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel}>Annuler</button>
        <button type="submit" className="btn btn-primary" disabled={isLoading}>
          {isLoading ? 'Enregistrement…' : 'Enregistrer le paiement'}
        </button>
      </div>
    </form>
  );
}

export default PaiementForm;