export const setupTokenExpirationCheck = (onExpired) => {
  const checkToken = () => {
    const token = localStorage.getItem('token');
    if (token) {
      try {
        // Décoder le token pour vérifier l'expiration
        const payload = JSON.parse(atob(token.split('.')[1]));
        const exp = payload.exp * 1000; // Convertir en millisecondes
        const now = Date.now();
        
        if (exp <= now) {
          // Token expiré
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          onExpired();
        }
      } catch (e) {
        console.error('Erreur lors du décodage du token', e);
      }
    }
  };

  // Vérifier au chargement
  checkToken();

  // Vérifier toutes les minutes
  const interval = setInterval(checkToken, 60000);

  return () => clearInterval(interval);
};