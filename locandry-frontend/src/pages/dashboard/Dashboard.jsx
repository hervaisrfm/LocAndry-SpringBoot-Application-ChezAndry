import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { getEvolutionLoyers, getEvolutionOccupation, getRepartitionPaiements } from '../../services/statistiqueService';
import api from '../../services/api';
import RevenueChart from '../../components/charts/RevenueChart';
import OccupancyChart from '../../components/charts/OccupancyChart';
import PaymentStatusChart from '../../components/charts/PaymentStatusChart';
import FadeIn from '../../components/ui/FadeIn';
import ScaleIn from '../../components/ui/ScaleIn';
import './Dashboard.css';

function Dashboard() {
  const [dashboard, setDashboard] = useState(null);
  const [evolutionLoyers, setEvolutionLoyers] = useState([]);
  const [evolutionOccupation, setEvolutionOccupation] = useState([]);
  const [repartition, setRepartition] = useState({ payes: 0, en_retard: 0, impayes: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => { fetchData(); }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [dashboardData, loyersData, occupationData, repartitionData] = await Promise.all([
        api.get('/dashboard'),
        getEvolutionLoyers(),
        getEvolutionOccupation(),
        getRepartitionPaiements()
      ]);
      setDashboard(dashboardData.data);
      setEvolutionLoyers(loyersData);
      setEvolutionOccupation(occupationData);
      setRepartition(repartitionData);
    } catch (error) {
      console.error('Erreur chargement dashboard', error);
    } finally {
      setLoading(false);
    }
  };

  const formatMontant = (montant) => {
    if (!montant) return '0 Ar';
    return montant.toLocaleString('fr-MG') + ' Ar';
  };

  if (loading) {
    return (
      <div className="page">
        <div className="state-loading">
          <div className="spinner" />
          Chargement du tableau de bord…
        </div>
      </div>
    );
  }

  return (
    <FadeIn>
      <div className="page">
        {/* Titre */}
        <div className="page-header">
          <motion.h1
            className="page-title"
            initial={{ opacity: 0, x: -16 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 0.4 }}
          >
            Tableau de bord
          </motion.h1>
        </div>

        {/* Stat cards */}
        <div className="stats-grid">
          <ScaleIn delay={0.05}>
            <div className="stat-card loyers">
              <div className="stat-label">Loyers du mois</div>
              <div className="stat-value">
                {dashboard?.totalLoyersEncaisses?.toLocaleString('fr-MG')} Ar
              </div>
            </div>
          </ScaleIn>

          <ScaleIn delay={0.12}>
            <div className="stat-card occupation">
              <div className="stat-label">Taux d'occupation</div>
              <div className="stat-value">{dashboard?.tauxOccupation}%</div>
            </div>
          </ScaleIn>

          <ScaleIn delay={0.19}>
            <div className="stat-card impayes">
              <div className="stat-label">Impayés</div>
              <div className="stat-value">{dashboard?.totalImpayes}</div>
            </div>
          </ScaleIn>

          <ScaleIn delay={0.26}>
            <div className="stat-card charges">
              <div className="stat-label">Charges du mois</div>
              <div className="stat-value">
                {dashboard?.chargesTotales?.toLocaleString('fr-MG')} Ar
              </div>
              <div className="stat-details">
                <div className="detail-item">
                  <span className="detail-label">Eau</span>
                  <span className="detail-value">{formatMontant(dashboard?.chargesEau)}</span>
                </div>
                <div className="detail-item">
                  <span className="detail-label">Électricité</span>
                  <span className="detail-value">{formatMontant(dashboard?.chargesElec)}</span>
                </div>
              </div>
            </div>
          </ScaleIn>
        </div>

        {/* Charts */}
        <div className="charts-grid">
          <FadeIn direction="left" delay={0.2}>
            <div className="chart-card">
              <RevenueChart data={evolutionLoyers} />
            </div>
          </FadeIn>

          <FadeIn direction="up" delay={0.3}>
            <div className="chart-card">
              <OccupancyChart data={evolutionOccupation} />
            </div>
          </FadeIn>

          <FadeIn direction="right" delay={0.4}>
            <div className="chart-card">
              <PaymentStatusChart data={repartition} />
            </div>
          </FadeIn>
        </div>
      </div>
    </FadeIn>
  );
}

export default Dashboard;