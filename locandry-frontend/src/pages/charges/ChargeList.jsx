import React, { useState, useEffect, useCallback } from 'react';
import { FiPlus, FiTrash2, FiRefreshCw, FiAlertCircle, FiCheckCircle, FiFileText } from 'react-icons/fi';
import { motion } from 'framer-motion';
import { getFactures, createFacture, deleteFacture, genererCharges, getChargesByMoisAnnee, chargesExistent } from '../../services/chargeService';
import { exportFacturesEtChargesPDF } from '../../services/exportService';
import Modal from '../../components/ui/Modal';
import FactureForm from '../../components/forms/FactureForm';
import './ChargeList.css';

const MOIS_NOMS = ['Janvier','Février','Mars','Avril','Mai','Juin','Juillet','Août','Septembre','Octobre','Novembre','Décembre'];
const getMoisNom = (m) => MOIS_NOMS[m - 1];
const fmt = (m) => m ? new Intl.NumberFormat('fr-MG').format(m) + ' Ar' : '0 Ar';
const fmtDate = (d) => d ? new Date(d).toLocaleDateString('fr-FR') : '—';

function ChargeList() {
  const today = new Date();
  const [factures, setFactures] = useState([]);
  const [charges, setCharges] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedMois, setSelectedMois] = useState(today.getMonth() + 1);
  const [selectedAnnee, setSelectedAnnee] = useState(today.getFullYear());
  const [modalOpen, setModalOpen] = useState(false);
  const [generationLoading, setGenerationLoading] = useState(false);
  const [formLoading, setFormLoading] = useState(false);
  const [chargesGenerees, setChargesGenerees] = useState(false);

  const fetchCharges = useCallback(async () => {
    try { setCharges(await getChargesByMoisAnnee(selectedMois, selectedAnnee)); }
    catch (e) { console.error(e); }
  }, [selectedMois, selectedAnnee]);

  const checkChargesExist = useCallback(async () => {
    try { setChargesGenerees(await chargesExistent(selectedMois, selectedAnnee)); }
    catch (e) { console.error(e); }
  }, [selectedMois, selectedAnnee]);

  const fetchFactures = async () => {
    setLoading(true);
    try { setFactures(await getFactures()); }
    catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchFactures(); }, []);
  useEffect(() => { checkChargesExist(); fetchCharges(); }, [selectedMois, selectedAnnee, checkChargesExist, fetchCharges]);

  const handleSubmitFacture = async (formData) => {
    setFormLoading(true);
    try { await createFacture(formData); setModalOpen(false); fetchFactures(); }
    catch (e) { alert(e.response?.data?.message || 'Erreur'); }
    finally { setFormLoading(false); }
  };

  const handleDeleteFacture = async (id) => {
    if (window.confirm('Supprimer cette facture ?')) {
      try { await deleteFacture(id); fetchFactures(); }
      catch { alert('Erreur'); }
    }
  };

  const handleGenererCharges = async () => {
    setGenerationLoading(true);
    try {
      await genererCharges(selectedMois, selectedAnnee);
      setChargesGenerees(true);
      fetchCharges();
      alert('Charges générées avec succès !');
    } catch (e) { alert(e.response?.data?.message || 'Erreur génération'); }
    finally { setGenerationLoading(false); }
  };

  const totalCharges = charges.reduce((s, c) => s + (c.montantTotal || 0), 0);

  if (loading) return <div className="page"><div className="state-loading"><div className="spinner" /> Chargement…</div></div>;

  return (
    <div className="page">
      {/* Header */}
      <div className="page-header">
        <h1 className="page-title">Gestion des charges</h1>
        <button className="btn btn-success" onClick={() => setModalOpen(true)}>
          <FiPlus size={16} /><span>Ajouter facture JIRAMA</span>
        </button>
      </div>

      {/* Sélecteur de période */}
      <div className="period-selector">
        <div className="period-controls">
          <div className="period-group">
            <label>Mois</label>
            <select className="form-control" value={selectedMois}
              onChange={(e) => setSelectedMois(parseInt(e.target.value))}>
              {MOIS_NOMS.map((m, i) => <option key={i+1} value={i+1}>{m}</option>)}
            </select>
          </div>

          <div className="period-group">
            <label>Année</label>
            <select className="form-control" value={selectedAnnee}
              onChange={(e) => setSelectedAnnee(parseInt(e.target.value))}>
              {Array.from({ length: 5 }, (_, i) => 2024 + i).map(a =>
                <option key={a} value={a}>{a}</option>)}
            </select>
          </div>

          <button className="btn btn-primary" onClick={handleGenererCharges}
            disabled={generationLoading || chargesGenerees}>
            <FiRefreshCw size={15} style={{ animation: generationLoading ? 'spin 0.8s linear infinite' : 'none' }} />
            <span>{generationLoading ? 'Génération…' : 'Générer les charges'}</span>
          </button>

          <button className="btn btn-secondary" onClick={() => exportFacturesEtChargesPDF(selectedMois, selectedAnnee)}>
            <FiFileText size={15} /><span>Exporter rapport PDF</span>
          </button>
        </div>

        <div style={{ marginTop: 14 }}>
          {chargesGenerees ? (
            <div className="status-chip success">
              <FiCheckCircle size={14} /> Charges générées pour {getMoisNom(selectedMois)} {selectedAnnee}
            </div>
          ) : (
            <div className="status-chip warning">
              <FiAlertCircle size={14} /> Charges non générées pour cette période
            </div>
          )}
        </div>
      </div>

      {/* Factures JIRAMA */}
      <div className="section">
        <h2 className="section-title">Factures JIRAMA</h2>
        <div className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Période</th><th>N° Facture</th><th>Date</th>
                <th>Montant total</th><th>Eau (1/3)</th><th>Électricité (2/3)</th>
                <th className="actions-col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {factures.length === 0 ? (
                <tr><td colSpan="7" className="empty-row">Aucune facture enregistrée</td></tr>
              ) : (
                factures.map((f, i) => (
                  <motion.tr key={f.id}
                    initial={{ opacity: 0, x: -16 }} animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: i * 0.04, duration: 0.25 }}>
                    <td>{getMoisNom(f.mois)} {f.annee}</td>
                    <td><strong>{f.numeroFacture}</strong></td>
                    <td>{fmtDate(f.dateFacture)}</td>
                    <td className="montant-cell">{fmt(f.montantTotal)}</td>
                    <td>{fmt(f.montantEau)}</td>
                    <td>{fmt(f.montantElec)}</td>
                    <td className="actions">
                      <button className="btn-table-action delete"
                        onClick={() => handleDeleteFacture(f.id)} title="Supprimer">
                        <FiTrash2 size={15} />
                      </button>
                    </td>
                  </motion.tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Répartition des charges */}
      <div className="section">
        <h2 className="section-title">
          Répartition des charges — {getMoisNom(selectedMois)} {selectedAnnee}
        </h2>

        {charges.length === 0 ? (
          <div className="state-empty">
            <FiAlertCircle size={32} />
            <p>Aucune charge générée pour cette période</p>
          </div>
        ) : (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Logement</th><th>Locataire</th>
                  <th>Eau</th><th>Électricité</th><th>Total</th>
                </tr>
              </thead>
              <tbody>
                {charges.map((c) => (
                  <tr key={c.id}>
                    <td><strong>{c.logementNumero}</strong></td>
                    <td>{c.locatairePrenom} {c.locataireNom}</td>
                    <td>{fmt(c.montantEau)}</td>
                    <td>{fmt(c.montantElec)}</td>
                    <td className="montant-cell">{fmt(c.montantTotal)}</td>
                  </tr>
                ))}
                <tr className="total-row">
                  <td colSpan="4" style={{ textAlign: 'right' }}>Total général</td>
                  <td className="montant-cell">{fmt(totalCharges)}</td>
                </tr>
              </tbody>
            </table>
          </div>
        )}
      </div>

      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Ajouter une facture JIRAMA">
        <FactureForm onSubmit={handleSubmitFacture} onCancel={() => setModalOpen(false)} isLoading={formLoading} />
      </Modal>
    </div>
  );
}

export default ChargeList;