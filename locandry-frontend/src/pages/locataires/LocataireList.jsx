import React, { useState, useEffect } from 'react';
import { FiPlus, FiSearch, FiEdit2, FiTrash2, FiX } from 'react-icons/fi';
import { motion } from 'framer-motion';
import { getLocataires, createLocataire, updateLocataire, deleteLocataire, searchLocataires } from '../../services/locataireService';
import Modal from '../../components/ui/Modal';
import LocataireForm from '../../components/forms/LocataireForm';
import './LocataireList.css';

function LocataireList() {
  const [locataires, setLocataires] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingLocataire, setEditingLocataire] = useState(null);
  const [formLoading, setFormLoading] = useState(false);

  useEffect(() => { fetchLocataires(); }, []);

  const fetchLocataires = async () => {
    setLoading(true);
    try {
      const data = await getLocataires();
      setLocataires(data);
    } catch (error) {
      console.error('Erreur chargement locataires', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (searchTerm.trim()) {
      setLoading(true);
      try {
        const data = await searchLocataires(searchTerm);
        setLocataires(data);
      } catch (error) {
        console.error('Erreur recherche', error);
      } finally {
        setLoading(false);
      }
    } else {
      fetchLocataires();
    }
  };

  const handleOpenModal = (locataire = null) => {
    setEditingLocataire(locataire);
    setModalOpen(true);
  };

  const handleCloseModal = () => {
    setModalOpen(false);
    setEditingLocataire(null);
  };

  const handleSubmit = async (formData) => {
    setFormLoading(true);
    try {
      if (editingLocataire) {
        await updateLocataire(editingLocataire.id, formData);
      } else {
        await createLocataire(formData);
      }
      handleCloseModal();
      fetchLocataires();
    } catch (error) {
      console.error('Erreur sauvegarde', error);
      alert(error.response?.data?.message || 'Erreur lors de l\'enregistrement');
    } finally {
      setFormLoading(false);
    }
  };

  const handleDelete = async (id, nom, prenom) => {
    if (window.confirm(`Supprimer ${prenom} ${nom} ?`)) {
      try {
        await deleteLocataire(id);
        fetchLocataires();
      } catch (error) {
        alert('Erreur lors de la suppression');
      }
    }
  };

  if (loading && locataires.length === 0) {
    return (
      <div className="page">
        <div className="state-loading"><div className="spinner" /> Chargement…</div>
      </div>
    );
  }

  return (
    <div className="page">
      {/* Header */}
      <div className="page-header">
        <h1 className="page-title">Gestion des locataires</h1>
        <button className="btn btn-success" onClick={() => handleOpenModal()}>
          <FiPlus size={16} />
          <span>Ajouter un locataire</span>
        </button>
      </div>

      {/* Search */}
      <div className="filters-bar">
        <div className="input-wrapper" style={{ flex: 1 }}>
          <span className="input-icon"><FiSearch size={15} /></span>
          <input
            className="form-control"
            type="text"
            placeholder="Rechercher par nom ou prénom…"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
          />
          {searchTerm && (
            <button className="form-control-clear" onClick={() => { setSearchTerm(''); fetchLocataires(); }}>
              <FiX size={14} />
            </button>
          )}
        </div>
        <button className="btn btn-primary" onClick={handleSearch}>Rechercher</button>
      </div>

      {/* Table */}
      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Nom</th>
              <th>Prénom</th>
              <th>Email</th>
              <th>Téléphone</th>
              <th>Adresse</th>
              <th className="actions-col">Actions</th>
            </tr>
          </thead>
          <tbody>
            {locataires.length === 0 ? (
              <tr><td colSpan="6" className="empty-row">Aucun locataire trouvé</td></tr>
            ) : (
              locataires.map((loc, i) => (
                <motion.tr
                  key={loc.id}
                  initial={{ opacity: 0, x: -16 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: i * 0.04, duration: 0.25 }}
                >
                  <td><strong>{loc.nom}</strong></td>
                  <td>{loc.prenom}</td>
                  <td>{loc.email || '—'}</td>
                  <td>{loc.telephone || '—'}</td>
                  <td>{loc.adresse || '—'}</td>
                  <td className="actions">
                    <button className="btn-table-action edit" onClick={() => handleOpenModal(loc)} title="Modifier">
                      <FiEdit2 size={15} />
                    </button>
                    <button className="btn-table-action delete" onClick={() => handleDelete(loc.id, loc.nom, loc.prenom)} title="Supprimer">
                      <FiTrash2 size={15} />
                    </button>
                  </td>
                </motion.tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <Modal isOpen={modalOpen} onClose={handleCloseModal}
        title={editingLocataire ? 'Modifier le locataire' : 'Ajouter un locataire'}>
        <LocataireForm
          initialData={editingLocataire}
          onSubmit={handleSubmit}
          onCancel={handleCloseModal}
          isLoading={formLoading}
        />
      </Modal>
    </div>
  );
}

export default LocataireList;