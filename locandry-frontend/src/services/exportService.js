import api from './api';

const downloadPDF = (blob, filename) => {
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', filename);
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
};

export const exportLocatairesPDF = async () => {
  try {
    const response = await api.get('/export/locataires', {
      responseType: 'blob'
    });
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, 'locataires.pdf');
    } else {
      alert('Fichier vide');
    }
  } catch (error) {
    console.error('Erreur export locataires', error);
    alert('Erreur lors de l\'export');
  }
};

export const exportLogementsPDF = async () => {
  try {
    const response = await api.get('/export/logements', {
      responseType: 'blob'
    });
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, 'logements.pdf');
    } else {
      alert('Fichier vide');
    }
  } catch (error) {
    console.error('Erreur export logements', error);
    alert('Erreur lors de l\'export');
  }
};

export const exportContratsPDF = async () => {
  try {
    const response = await api.get('/export/contrats', {
      responseType: 'blob'
    });
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, 'contrats.pdf');
    } else {
      alert('Fichier vide');
    }
  } catch (error) {
    console.error('Erreur export contrats', error);
    alert('Erreur lors de l\'export');
  }
};

export const exportPaiementsParMoisPDF = async (mois, annee) => {
  try {
    const response = await api.get(`/export/paiements?mois=${mois}&annee=${annee}`, {
      responseType: 'blob'
    });
    // Vérifier si la réponse est un blob valide
    if (response.data && response.data.size > 0 && response.data.type === 'application/pdf') {
      downloadPDF(response.data, `paiements_${mois}_${annee}.pdf`);
    } else {
      // Si le blob est vide ou non PDF, afficher un message
      const text = await response.data.text();
      if (text && text.includes('error')) {
        alert(text);
      } else {
        alert('Aucune donnée à exporter');
      }
    }
  } catch (error) {
    console.error('Erreur export paiements', error);
    // Ne pas afficher d'alerte si c'est une erreur de réseau mais que le téléchargement a réussi
    if (error.code !== 'ERR_NETWORK') {
      alert('Erreur lors de l\'export');
    }
  }
};

export const exportChargesParMoisPDF = async (mois, annee) => {
  try {
    const response = await api.get(`/export/charges?mois=${mois}&annee=${annee}`, {
      responseType: 'blob'
    });
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, `charges_${mois}_${annee}.pdf`);
    } else {
      alert('Aucune donnée à exporter');
    }
  } catch (error) {
    console.error('Erreur export charges', error);
    if (error.code !== 'ERR_NETWORK') {
      alert('Erreur lors de l\'export');
    }
  }
};

export const exportImpayesPDF = async (mois, annee) => {
  try {
    const response = await api.get(`/export/impayes?mois=${mois}&annee=${annee}`, {
      responseType: 'blob'
    });
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, `impayes_${mois}_${annee}.pdf`);
    } else {
      alert('Aucune donnée à exporter');
    }
  } catch (error) {
    console.error('Erreur export impayes', error);
    if (error.code !== 'ERR_NETWORK') {
      alert('Erreur lors de l\'export');
    }
  }
};

export const exportFacturesEtChargesPDF = async (mois, annee) => {
  try {
    const response = await api.get(`/export/factures-charges?mois=${mois}&annee=${annee}`, {
      responseType: 'blob'
    });
    // Vérifier si la réponse est un blob valide
    if (response.data && response.data.size > 0) {
      downloadPDF(response.data, `rapport_charges_${mois}_${annee}.pdf`);
    } else {
      alert('Aucune donnée à exporter');
    }
  } catch (error) {
    console.error('Erreur export rapport charges', error);
    // Ne pas afficher d'alerte si le téléchargement a réussi malgré l'erreur
    if (error.code !== 'ERR_NETWORK' && error.response?.status !== 200) {
      alert('Erreur lors de l\'export du rapport');
    }
  }
};