import React, { useState, useEffect, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { FiBell, FiCheck, FiX, FiAlertCircle, FiCheckCircle, FiClock } from 'react-icons/fi';
import { getNotifications, marquerCommeLue, marquerToutesCommeLues } from '../../services/notificationService';
import './NotificationDropdown.css';

function NotificationDropdown() {
  const [isOpen, setIsOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(false);
  const dropdownRef = useRef(null);

  // ✅ NOUVEAU : Charger les notifications au montage du composant
  useEffect(() => {
    fetchNotifications();
  }, []);

  // Rafraîchir les notifications quand on ouvre le dropdown
  useEffect(() => {
    if (isOpen) {
      fetchNotifications();
    }
  }, [isOpen]);

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const data = await getNotifications();
      setNotifications(data);
    } catch (error) {
      console.error('Erreur chargement notifications', error);
    } finally {
      setLoading(false);
    }
  };

  const handleMarquerLue = async (id) => {
    try {
      await marquerCommeLue(id);
      setNotifications(notifications.filter(n => n.id !== id));
    } catch (error) {
      console.error('Erreur', error);
    }
  };

  const handleMarquerToutesLues = async () => {
    try {
      await marquerToutesCommeLues();
      setNotifications([]);
    } catch (error) {
      console.error('Erreur', error);
    }
  };

  const getIcon = (type) => {
    switch(type) {
      case 'Paiement_confirmation':
        return <FiCheckCircle className="icon-success" />;
      case 'Paiement_rappel':
        return <FiAlertCircle className="icon-warning" />;
      case 'Facture_generee':
        return <FiClock className="icon-info" />;
      default:
        return <FiBell />;
    }
  };

  const getTypeLabel = (type) => {
    switch(type) {
      case 'Paiement_confirmation':
        return 'Confirmation';
      case 'Paiement_rappel':
        return 'Rappel';
      case 'Facture_generee':
        return 'Facture';
      default:
        return type;
    }
  };

  const nonLuesCount = notifications.length;

  return (
    <div className="notification-dropdown" ref={dropdownRef}>
      <button 
        className={`notification-btn ${nonLuesCount > 0 ? 'has-notifications' : ''}`}
        onClick={() => setIsOpen(!isOpen)}
      >
        <FiBell size={20} />
        {nonLuesCount > 0 && (
          <span className="notification-badge">{nonLuesCount}</span>
        )}
      </button>

      <AnimatePresence>
        {isOpen && (
          <motion.div 
            className="dropdown-menu"
            initial={{ opacity: 0, y: -10, scale: 0.95 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: -10, scale: 0.95 }}
            transition={{ duration: 0.2 }}
          >
            <div className="dropdown-header">
              <h3>Notifications</h3>
              {notifications.length > 0 && (
                <button className="mark-all-read" onClick={handleMarquerToutesLues}>
                  Tout marquer comme lu
                </button>
              )}
            </div>

            <div className="dropdown-content">
              {loading ? (
                <div className="loading-notifications">Chargement...</div>
              ) : notifications.length === 0 ? (
                <div className="empty-notifications">
                  <FiBell size={32} />
                  <p>Aucune notification</p>
                </div>
              ) : (
                notifications.map((notif, index) => (
                  <motion.div
                    key={notif.id}
                    className="notification-item"
                    initial={{ opacity: 0, x: -20 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: index * 0.05 }}
                  >
                    <div className="notification-icon">
                      {getIcon(notif.type)}
                    </div>
                    <div className="notification-content">
                      <div className="notification-header">
                        <span className="notification-type">{getTypeLabel(notif.type)}</span>
                        <span className="notification-date">
                          {new Date(notif.dateCreation).toLocaleDateString('fr-FR')}
                        </span>
                      </div>
                      <p className="notification-message">{notif.message}</p>
                    </div>
                    <button 
                      className="notification-close"
                      onClick={() => handleMarquerLue(notif.id)}
                    >
                      <FiX size={14} />
                    </button>
                  </motion.div>
                ))
              )}
            </div>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}

export default NotificationDropdown;