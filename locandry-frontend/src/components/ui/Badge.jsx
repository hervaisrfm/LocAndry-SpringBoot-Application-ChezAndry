import React from 'react';
import './Badge.css';

/**
 * Badge — utilise le système global.css
 *
 * Props:
 *  status : 'Libre' | 'Occupé' | 'En_travaux'
 *           'success' | 'warning' | 'danger' | 'info' | 'default'
 *           'Actif' | 'Terminé' | 'Résilié'
 *           'Payé' | 'En_retard' | 'Impayé'
 */
function Badge({ status, children }) {
  const classMap = {
    // Logements
    Libre:      'badge badge-success',
    Occupé:     'badge badge-warning',
    En_travaux: 'badge badge-danger',
    // Contrats
    Actif:      'badge badge-success',
    Terminé:    'badge badge-default',
    Résilié:    'badge badge-danger',
    // Paiements
    Payé:       'badge badge-success',
    En_retard:  'badge badge-warning',
    Impayé:     'badge badge-danger',
    // Génériques
    success:    'badge badge-success',
    warning:    'badge badge-warning',
    danger:     'badge badge-danger',
    info:       'badge badge-info',
    default:    'badge badge-default',
  };

  const cls = classMap[status] || 'badge badge-default';

  return <span className={cls}>{children || status}</span>;
}

export default Badge;