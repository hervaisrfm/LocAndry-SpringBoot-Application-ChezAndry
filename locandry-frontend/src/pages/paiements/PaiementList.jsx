import React, { useState, useEffect } from 'react';
import { FiPlus, FiSearch, FiTrash2, FiDownload, FiX, FiAlertCircle, FiEdit2 } from 'react-icons/fi';
import { motion } from 'framer-motion';
import { getPaiements, createPaiement, updatePaiement, deletePaiement, telechargerRecu, getImpayesDuMois, getRetardsDuMois } from '../../services/paiementService';
import { exportPaiementsParMoisPDF } from '../../services/exportService';
import { getContratsActifs } from '../../services/contratService';
import Modal from '../../components/ui/Modal';
import PaiementForm from '../../components/forms/PaiementForm';
import Badge from '../../components/ui/Badge';
import './PaiementList.css';

function PaiementList() {
  const [paiements, setPaiements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [showAlertes, setShowAlertes] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [formLoading, setFormLoading] = useState(false);
  const [contratsActifs, setContratsActifs] = useState([]);
  const [impayes, setImpayes] = useState([]);
  const [retards, setRetards] = useState([]);
  const [editingPaiement, setEditingPaiement] = useState(null);
  const [exportMois, setExportMois] = useState(new Date().getMonth() + 1);
  const [exportAnnee, setExportAnnee] = useState(new Date().getFullYear());

  useEffect(() => { fetchData(); }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [p, c, i, r] = await Promise.all([
        getPaiements(), getContratsActifs(), getImpayesDuMois(), getRetardsDuMois()
      ]);
      setPaiements(p); setContratsActifs(c); setImpayes(i); setRetards(r);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const filtered = paiements.filter(p => {
    if (!searchTerm) return true;
    const s = searchTerm.toLowerCase();
    return p.locataireNom?.toLowerCase().includes(s) ||
           p.locatairePrenom?.toLowerCase().includes(s) ||
           p.logementNumero?.toLowerCase().includes(s) ||
           p.reference?.toLowerCase().includes(s);
  });

  const handleOpenModal  = () => setModalOpen(true);
  const handleCloseModal = () => { setModalOpen(false); setEditingPaiement(null); };

  const handleSubmit = async (formData) => {
    setFormLoading(true);
    try {
      if (editingPaiement) await updatePaiement(editingPaiement.id, formData);
      else await createPaiement(formData);
      handleCloseModal(); fetchData();
    } catch (e) { alert(e.response?.data?.message || 'Erreur'); }
    finally { setFormLoading(false); }
  };

  const handleEdit   = (p) => { setEditingPaiement(p); setModalOpen(true); };
  const handleDelete = async (id) => {
    if (window.confirm('Supprimer ce paiement ?')) {
      try { await deletePaiement(id); fetchData(); }
      catch { alert('Erreur'); }
    }
  };

  const handleDownload = async (id) => {
    try {
      const blob = await telechargerRecu(id);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = `recu_${id}.pdf`;
      document.body.appendChild(a); a.click(); a.remove();
      window.URL.revokeObjectURL(url);
    } catch { alert('Erreur téléchargement'); }
  };

  const fmt     = (m) => new Intl.NumberFormat('fr-MG').format(m) + ' Ar';
  const fmtDate = (d) => d ? new Date(d).toLocaleDateString('fr-FR') : '—';

  const statutBadge = (s) => {
    const map = { 'Payé': 'success', 'En_retard': 'warning', 'Impayé': 'danger' };
    return <Badge status={map[s] || 'default'}>{s === 'En_retard' ? 'En retard' : s}</Badge>;
  };

  const moisLabels = ['Jan','Fév','Mar','Avr','Mai','Juin','Juil','Aoû','Sep','Oct','Nov','Déc'];

  if (loading) return <div className="page"><div className="state-loading"><div className="spinner" /> Chargement…</div></div>;

  return (
    <div className="page">
      <div className="page-header">
        <h1 className="page-title">Gestion des paiements</h1>
        <div className="page-header-actions">
          <button className="btn btn-success" onClick={handleOpenModal}>
            <FiPlus size={16} /><span>Enregistrer un paiement</span>
          </button>
          <div className="export-section">
            <select className="form-control" style={{ width: 'auto' }}
              value={exportMois} onChange={(e) => setExportMois(parseInt(e.target.value))}>
              {moisLabels.map((m, i) => <option key={i+1} value={i+1}>{m}</option>)}
            </select>
            <select className="form-control" style={{ width: 'auto' }}
              value={exportAnnee} onChange={(e) => setExportAnnee(parseInt(e.target.value))}>
              {[2024,2025,2026,2027].map(a => <option key={a} value={a}>{a}</option>)}
            </select>
            <button className="btn btn-primary" onClick={() => exportPaiementsParMoisPDF(exportMois, exportAnnee)}>
              <FiDownload size={15} /><span>Exporter PDF</span>
            </button>
          </div>
        </div>
      </div>

      {/* Alertes */}
      {(impayes.length > 0 || retards.length > 0) && (
        <div className="alert-panel warning">
          <div className="alert-panel-header"><FiAlertCircle size={15} /> Alertes du mois</div>
          {impayes.length > 0 && (
            <div className="alert-panel-item">⚠️ {impayes.length} paiement(s) impayé(s) ce mois</div>
          )}
          {retards.length > 0 && (
            <div className="alert-panel-item">⏰ {retards.length} paiement(s) en retard</div>
          )}
        </div>
      )}

      {/* Filters */}
      <div className="filters-bar">
        <div className="input-wrapper" style={{ flex: 1 }}>
          <span className="input-icon"><FiSearch size={15} /></span>
          <input className="form-control" type="text"
            placeholder="Rechercher par locataire, logement ou référence…"
            value={searchTerm} onChange={(e) => setSearchTerm(e.target.value)} />
          {searchTerm && (
            <button className="form-control-clear" onClick={() => setSearchTerm('')}><FiX size={14} /></button>
          )}
        </div>
        <label className="toggle-label">
          <input type="checkbox" checked={showAlertes} onChange={(e) => setShowAlertes(e.target.checked)} />
          <span>Impayés / retards uniquement</span>
        </label>
      </div>

      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Date</th><th>Logement</th><th>Locataire</th><th>Mois/Année</th>
              <th>Montant</th><th>Mode</th><th>Référence</th><th>Statut</th>
              <th className="actions-col">Actions</th>
            </tr>
          </thead>
          <tbody>
            {filtered.length === 0 ? (
              <tr><td colSpan="9" className="empty-row">Aucun paiement trouvé</td></tr>
            ) : (
              filtered
                .filter(p => !showAlertes || p.statut === 'Impayé' || p.statut === 'En_retard')
                .map((p, i) => (
                  <motion.tr key={p.id}
                    initial={{ opacity: 0, x: -16 }} animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: i * 0.04, duration: 0.25 }}>
                    <td>{fmtDate(p.datePaiement)}</td>
                    <td><strong>{p.logementNumero}</strong></td>
                    <td>{p.locatairePrenom} {p.locataireNom}</td>
                    <td>{p.mois}/{p.annee}</td>
                    <td className="montant-cell">{fmt(p.montant)}</td>
                    <td>{p.modePaiement?.replace('_', ' ') || '—'}</td>
                    <td>{p.reference || '—'}</td>
                    <td>{statutBadge(p.statut)}</td>
                    <td className="actions">
                      {p.statut === 'Impayé' && (
                        <button className="btn-table-action edit" onClick={() => handleEdit(p)} title="Payer"><FiEdit2 size={15} /></button>
                      )}
                      {p.statut === 'Payé' && (
                        <button className="btn-table-action info" onClick={() => handleDownload(p.id)} title="Télécharger reçu"><FiDownload size={15} /></button>
                      )}
                      <button className="btn-table-action delete" onClick={() => handleDelete(p.id)} title="Supprimer"><FiTrash2 size={15} /></button>
                    </td>
                  </motion.tr>
                ))
            )}
          </tbody>
        </table>
      </div>

      <Modal isOpen={modalOpen} onClose={handleCloseModal}
        title={editingPaiement ? 'Payer une échéance' : 'Enregistrer un paiement'}>
        <PaiementForm initialData={editingPaiement} contratsActifs={contratsActifs}
          onSubmit={handleSubmit} onCancel={handleCloseModal} isLoading={formLoading} />
      </Modal>
    </div>
  );
}

export default PaiementList;