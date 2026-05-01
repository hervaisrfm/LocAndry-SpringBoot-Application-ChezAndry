import React, { useState, useEffect } from 'react';
import { FiPlus, FiSearch, FiEdit2, FiTrash2, FiX, FiFilter } from 'react-icons/fi';
import { motion } from 'framer-motion';
import { getLogements, createLogement, updateLogement, deleteLogement, getLogementsByStatut, getLogementsByType } from '../../services/logementService';
import Modal from '../../components/ui/Modal';
import LogementForm from '../../components/forms/LogementForm';
import Badge from '../../components/ui/Badge';
import './LogementList.css';

function LogementList() {
  const [logements, setLogements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterStatut, setFilterStatut] = useState('');
  const [filterType, setFilterType] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingLogement, setEditingLogement] = useState(null);
  const [formLoading, setFormLoading] = useState(false);
  const [showFilters, setShowFilters] = useState(false);

  useEffect(() => { fetchLogements(); }, []);

  const fetchLogements = async () => {
    setLoading(true);
    try { setLogements(await getLogements()); }
    catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const applyFilters = async () => {
    setLoading(true);
    try {
      let data;
      if (filterStatut && filterType) {
        const byS = await getLogementsByStatut(filterStatut);
        const byT = await getLogementsByType(filterType);
        data = byS.filter(l => byT.some(t => t.id === l.id));
      } else if (filterStatut) { data = await getLogementsByStatut(filterStatut); }
      else if (filterType)   { data = await getLogementsByType(filterType); }
      else                   { data = await getLogements(); }
      if (searchTerm) data = data.filter(l => l.numero.toLowerCase().includes(searchTerm.toLowerCase()));
      setLogements(data);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const resetFilters = () => { setFilterStatut(''); setFilterType(''); setSearchTerm(''); fetchLogements(); };

  const handleOpenModal = (logement = null) => { setEditingLogement(logement); setModalOpen(true); };
  const handleCloseModal = () => { setModalOpen(false); setEditingLogement(null); };

  const handleSubmit = async (formData) => {
    setFormLoading(true);
    try {
      if (editingLogement) await updateLogement(editingLogement.id, formData);
      else await createLogement(formData);
      handleCloseModal(); fetchLogements();
    } catch (e) { alert(e.response?.data?.message || 'Erreur lors de l\'enregistrement'); }
    finally { setFormLoading(false); }
  };

  const handleDelete = async (id, numero) => {
    if (window.confirm(`Supprimer le logement ${numero} ?`)) {
      try { await deleteLogement(id); fetchLogements(); }
      catch { alert('Erreur lors de la suppression'); }
    }
  };

  const fmt = (m) => new Intl.NumberFormat('fr-MG').format(m) + ' Ar';

  if (loading && logements.length === 0) {
    return <div className="page"><div className="state-loading"><div className="spinner" /> Chargement…</div></div>;
  }

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">Gestion des logements</h1>
        <button className="btn btn-success" onClick={() => handleOpenModal()}>
          <FiPlus size={16} /><span>Ajouter un logement</span>
        </button>
      </div>

      {/* Search + filter toggle */}
      <div className="filters-bar">
        <div className="input-wrapper" style={{ flex: 1 }}>
          <span className="input-icon"><FiSearch size={15} /></span>
          <input className="form-control" type="text" placeholder="Rechercher par numéro…"
            value={searchTerm} onChange={(e) => setSearchTerm(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && applyFilters()} />
          {searchTerm && (
            <button className="form-control-clear" onClick={() => { setSearchTerm(''); fetchLogements(); }}>
              <FiX size={14} />
            </button>
          )}
        </div>
        <button className={`btn btn-secondary`} onClick={() => setShowFilters(!showFilters)}>
          <FiFilter size={15} /><span>Filtres</span>
        </button>
        <button className="btn btn-primary" onClick={applyFilters}>Rechercher</button>
      </div>

      {showFilters && (
        <div className="filter-panel">
          <div className="filter-group">
            <label>Statut</label>
            <select className="form-control" value={filterStatut} onChange={(e) => setFilterStatut(e.target.value)}>
              <option value="">Tous</option>
              <option value="Libre">Libre</option>
              <option value="Occupé">Occupé</option>
              <option value="En_travaux">En travaux</option>
            </select>
          </div>
          <div className="filter-group">
            <label>Type</label>
            <select className="form-control" value={filterType} onChange={(e) => setFilterType(e.target.value)}>
              <option value="">Tous</option>
              <option value="Simple">Simple</option>
              <option value="Intermediaire">Intermédiaire</option>
              <option value="VIP">VIP</option>
            </select>
          </div>
          <button className="btn btn-secondary btn-sm" onClick={resetFilters}>Réinitialiser</button>
        </div>
      )}

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Numéro</th><th>Type</th><th>Loyer de base</th>
              <th>Capacité</th><th>Statut</th><th className="actions-col">Actions</th>
            </tr>
          </thead>
          <tbody>
            {logements.length === 0 ? (
              <tr><td colSpan="6" className="empty-row">Aucun logement trouvé</td></tr>
            ) : (
              logements.map((log, i) => (
                <motion.tr key={log.id}
                  initial={{ opacity: 0, x: -16 }} animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: i * 0.04, duration: 0.25 }}>
                  <td><strong>{log.numero}</strong></td>
                  <td>{log.type}</td>
                  <td className="montant-cell">{fmt(log.loyerBase)}</td>
                  <td>{log.capaciteMax} pers.</td>
                  <td><Badge status={log.statut}>{log.statut === 'En_travaux' ? 'En travaux' : log.statut}</Badge></td>
                  <td className="actions">
                    <button className="btn-table-action edit" onClick={() => handleOpenModal(log)} title="Modifier"><FiEdit2 size={15} /></button>
                    <button className="btn-table-action delete" onClick={() => handleDelete(log.id, log.numero)} title="Supprimer"><FiTrash2 size={15} /></button>
                  </td>
                </motion.tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <Modal isOpen={modalOpen} onClose={handleCloseModal}
        title={editingLogement ? 'Modifier le logement' : 'Ajouter un logement'}>
        <LogementForm initialData={editingLogement} onSubmit={handleSubmit}
          onCancel={handleCloseModal} isLoading={formLoading} />
      </Modal>
    </div>
  );
}

export default LogementList;