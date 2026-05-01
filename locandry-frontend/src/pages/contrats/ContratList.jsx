import React, { useState, useEffect, useCallback } from 'react';
import { FiPlus, FiSearch, FiEdit2, FiTrash2, FiX, FiCheckCircle, FiXCircle } from 'react-icons/fi';
import { motion } from 'framer-motion';
import { getContrats, createContrat, updateContrat, deleteContrat, terminerContrat, resilierContrat, getContratsActifs } from '../../services/contratService';
import { getLocataires } from '../../services/locataireService';
import { getLogementsDisponibles } from '../../services/logementService';
import Modal from '../../components/ui/Modal';
import ContratForm from '../../components/forms/ContratForm';
import Badge from '../../components/ui/Badge';
import './ContratList.css';

function ContratList() {
  const [contrats, setContrats] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [showActifsOnly, setShowActifsOnly] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingContrat, setEditingContrat] = useState(null);
  const [formLoading, setFormLoading] = useState(false);
  const [locataires, setLocataires] = useState([]);
  const [logementsDisponibles, setLogementsDisponibles] = useState([]);

  const fetchContrats = useCallback(async () => {
    try {
      const data = showActifsOnly ? await getContratsActifs() : await getContrats();
      setContrats(data);
    } catch (e) { console.error(e); }
  }, [showActifsOnly]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [locData, logData] = await Promise.all([getLocataires(), getLogementsDisponibles()]);
      setLocataires(locData); setLogementsDisponibles(logData);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchContrats(); }, [fetchContrats]);
  useEffect(() => { fetchData(); }, []);

  const filtered = contrats.filter(c => {
    if (!searchTerm) return true;
    const s = searchTerm.toLowerCase();
    return c.locataireNom?.toLowerCase().includes(s) ||
           c.locatairePrenom?.toLowerCase().includes(s) ||
           c.logementNumero?.toLowerCase().includes(s);
  });

  const handleOpenModal  = (c = null) => { setEditingContrat(c); setModalOpen(true); };
  const handleCloseModal = () => { setModalOpen(false); setEditingContrat(null); };

  const handleSubmit = async (formData) => {
    setFormLoading(true);
    try {
      if (editingContrat) await updateContrat(editingContrat.id, formData);
      else await createContrat(formData);
      handleCloseModal(); fetchData(); fetchContrats();
    } catch (e) { alert(e.response?.data?.message || 'Erreur'); }
    finally { setFormLoading(false); }
  };

  const handleTerminer = async (id, num) => {
    if (window.confirm(`Terminer le contrat du logement ${num} ?`)) {
      try { await terminerContrat(id); fetchContrats(); fetchData(); }
      catch { alert('Erreur'); }
    }
  };

  const handleResilier = async (id, num) => {
    if (window.confirm(`Résilier le contrat du logement ${num} ?`)) {
      try { await resilierContrat(id); fetchContrats(); fetchData(); }
      catch { alert('Erreur'); }
    }
  };

  const handleDelete = async (id, num) => {
    if (window.confirm(`Supprimer le contrat du logement ${num} ?`)) {
      try { await deleteContrat(id); fetchContrats(); fetchData(); }
      catch { alert('Erreur'); }
    }
  };

  const fmt     = (m) => new Intl.NumberFormat('fr-MG').format(m) + ' Ar';
  const fmtDate = (d) => d ? new Date(d).toLocaleDateString('fr-FR') : '—';

  const statutBadge = (s) => {
    const map = { Actif: 'success', Terminé: 'default', Résilié: 'danger' };
    return <Badge status={map[s] || 'default'}>{s}</Badge>;
  };

  if (loading && locataires.length === 0) {
    return <div className="page"><div className="state-loading"><div className="spinner" /> Chargement…</div></div>;
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">Gestion des contrats</h1>
        <button className="btn btn-success" onClick={() => handleOpenModal()}>
          <FiPlus size={16} /><span>Nouveau contrat</span>
        </button>
      </div>

      <div className="filters-bar">
        <div className="input-wrapper" style={{ flex: 1 }}>
          <span className="input-icon"><FiSearch size={15} /></span>
          <input className="form-control" type="text"
            placeholder="Rechercher par locataire ou logement…"
            value={searchTerm} onChange={(e) => setSearchTerm(e.target.value)} />
          {searchTerm && (
            <button className="form-control-clear" onClick={() => setSearchTerm('')}><FiX size={14} /></button>
          )}
        </div>
        <label className="toggle-label">
          <input type="checkbox" checked={showActifsOnly} onChange={(e) => setShowActifsOnly(e.target.checked)} />
          <span>Actifs uniquement</span>
        </label>
      </div>

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Logement</th><th>Locataire</th><th>Début</th><th>Fin</th>
              <th>Loyer</th><th>Occupants</th><th>Statut</th><th className="actions-col">Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.length === 0 ? (
              <tr><td colSpan="8" className="empty-row">Aucun contrat trouvé</td></tr>
            ) : (
              filtered.map((c, i) => (
                <motion.tr key={c.id}
                  initial={{ opacity: 0, x: -16 }} animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: i * 0.04, duration: 0.25 }}>
                  <td>
                    <strong>{c.logementNumero}</strong>
                    <small>{c.logementType}</small>
                  </td>
                  <td>{c.locatairePrenom} {c.locataireNom}</td>
                  <td>{fmtDate(c.dateDebut)}</td>
                  <td>{fmtDate(c.dateFin)}</td>
                  <td className="montant-cell">{fmt(c.montantLoyer)}</td>
                  <td>{c.nombreOccupants}</td>
                  <td>{statutBadge(c.statut)}</td>
                  <td className="actions">
                    <button className="btn-table-action edit" onClick={() => handleOpenModal(c)} title="Modifier"><FiEdit2 size={15} /></button>
                    {c.statut === 'Actif' && <>
                      <button className="btn-table-action success" onClick={() => handleTerminer(c.id, c.logementNumero)} title="Terminer"><FiCheckCircle size={15} /></button>
                      <button className="btn-table-action warning" onClick={() => handleResilier(c.id, c.logementNumero)} title="Résilier"><FiXCircle size={15} /></button>
                    </>}
                    <button className="btn-table-action delete" onClick={() => handleDelete(c.id, c.logementNumero)} title="Supprimer"><FiTrash2 size={15} /></button>
                  </td>
                </motion.tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <Modal isOpen={modalOpen} onClose={handleCloseModal}
        title={editingContrat ? 'Modifier le contrat' : 'Nouveau contrat de location'}>
        <ContratForm initialData={editingContrat} locataires={locataires}
          logementsDisponibles={logementsDisponibles} onSubmit={handleSubmit}
          onCancel={handleCloseModal} isLoading={formLoading} />
      </Modal>
    </div>
  );
}

export default ContratList;