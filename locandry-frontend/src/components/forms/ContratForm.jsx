import React, { useState, useEffect } from 'react';
import { FiUser, FiHome, FiCalendar, FiUsers } from 'react-icons/fi';
import { FaMoneyBillWave } from 'react-icons/fa';
import './ContratForm.css';

function ContratForm({ initialData, locataires, logementsDisponibles, onSubmit, onCancel, isLoading }) {
  const [formData, setFormData] = useState({
    locataireId: '', logementId: '', dateDebut: '', dateFin: '',
    montantLoyer: '', nombreOccupants: '1', etatLieuxEntree: '', statut: 'Actif'
  });
  const [selectedLogement, setSelectedLogement] = useState(null);
  const isReadOnly = initialData && initialData.statut !== 'Actif';

  useEffect(() => {
    if (initialData) setFormData({
      locataireId:     initialData.locataireId     || '',
      logementId:      initialData.logementId      || '',
      dateDebut:       initialData.dateDebut        || '',
      dateFin:         initialData.dateFin          || '',
      montantLoyer:    initialData.montantLoyer     || '',
      nombreOccupants: initialData.nombreOccupants  || '1',
      etatLieuxEntree: initialData.etatLieuxEntree  || '',
      statut:          initialData.statut           || 'Actif',
    });
  }, [initialData]);

  useEffect(() => {
    if (formData.logementId && logementsDisponibles) {
      const log = logementsDisponibles.find(l => l.id === parseInt(formData.logementId));
      setSelectedLogement(log);
      if (log && !initialData) setFormData(p => ({ ...p, montantLoyer: log.loyerBase }));
    }
  }, [formData.logementId, logementsDisponibles, initialData]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(p => ({ ...p, [name]: value }));
    if (name === 'nombreOccupants' && selectedLogement && parseInt(value) > selectedLogement.capaciteMax) {
      alert(`Capacité maximale : ${selectedLogement.capaciteMax}`);
      setFormData(p => ({ ...p, nombreOccupants: selectedLogement.capaciteMax }));
    }
  };

  const handleSubmit = (e) => { e.preventDefault(); onSubmit(formData); };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-row">
        <div className="form-group">
          <label>Locataire *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiUser size={15} /></span>
            <select className="form-control" name="locataireId" value={formData.locataireId}
              onChange={handleChange} required disabled={isReadOnly}>
              <option value="">Sélectionner…</option>
              {locataires.map(l => <option key={l.id} value={l.id}>{l.prenom} {l.nom}</option>)}
            </select>
          </div>
        </div>
        <div className="form-group">
          <label>Logement *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiHome size={15} /></span>
            <select className="form-control" name="logementId" value={formData.logementId}
              onChange={handleChange} required disabled={isReadOnly}>
              <option value="">Sélectionner…</option>
              {logementsDisponibles.map(l =>
                <option key={l.id} value={l.id}>{l.numero} — {l.type} ({l.loyerBase.toLocaleString()} Ar)</option>)}
            </select>
          </div>
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Date de début *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <input className="form-control" type="date" name="dateDebut"
              value={formData.dateDebut} onChange={handleChange} required disabled={isReadOnly} />
          </div>
        </div>
        <div className="form-group">
          <label>Date de fin (optionnel)</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <input className="form-control" type="date" name="dateFin"
              value={formData.dateFin} onChange={handleChange} disabled={isReadOnly} />
          </div>
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Loyer mensuel *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FaMoneyBillWave size={15} /></span>
            <input className="form-control" type="number" name="montantLoyer"
              value={formData.montantLoyer} onChange={handleChange} required disabled={isReadOnly} />
          </div>
        </div>
        <div className="form-group">
          <label>Nombre d'occupants *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiUsers size={15} /></span>
            <input className="form-control" type="number" name="nombreOccupants"
              value={formData.nombreOccupants} onChange={handleChange}
              required min="1" max={selectedLogement?.capaciteMax || 10} disabled={isReadOnly} />
          </div>
          {selectedLogement && <span className="form-hint">Max : {selectedLogement.capaciteMax} personne(s)</span>}
        </div>
      </div>

      <div className="form-group">
        <label>État des lieux entrée</label>
        <textarea className="form-control" name="etatLieuxEntree" rows="3"
          value={formData.etatLieuxEntree} onChange={handleChange}
          placeholder="Description de l'état du logement à l'entrée…" disabled={isReadOnly} />
      </div>

      {initialData && (
        <div className="form-group">
          <label>Statut</label>
          <select className="form-control" name="statut" value={formData.statut} onChange={handleChange}>
            <option value="Actif">Actif</option>
            <option value="Terminé">Terminé</option>
            <option value="Résilié">Résilié</option>
          </select>
        </div>
      )}

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel}>Annuler</button>
        <button type="submit" className="btn btn-primary" disabled={isLoading || isReadOnly}>
          {isLoading ? 'Enregistrement…' : (initialData ? 'Modifier' : 'Créer le contrat')}
        </button>
      </div>
    </form>
  );
}

export default ContratForm;