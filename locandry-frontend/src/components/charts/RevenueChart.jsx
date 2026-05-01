// RevenueChart.jsx
import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

function RevenueChart({ data }) {
  return (
    <div className="chart-container">
      <h3>Évolution des loyers</h3>
      <ResponsiveContainer width="100%" height={280}>
        <LineChart data={data} margin={{ top: 4, right: 8, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="rgba(44,62,80,0.07)" />
          <XAxis dataKey="mois" tick={{ fontSize: 12, fill: '#94a3b2' }} axisLine={false} tickLine={false} />
          <YAxis tickFormatter={(v) => `${(v/1000).toFixed(0)}k`} tick={{ fontSize: 12, fill: '#94a3b2' }} axisLine={false} tickLine={false} />
          <Tooltip
            formatter={(v) => [`${v.toLocaleString('fr-MG')} Ar`, 'Loyers']}
            contentStyle={{ borderRadius: 10, border: '1px solid rgba(44,62,80,0.12)', fontSize: 13 }}
          />
          <Line type="monotone" dataKey="montant" stroke="#2C3E50" strokeWidth={2.5}
            dot={{ r: 3, fill: '#2C3E50' }} activeDot={{ r: 5 }} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}

export default RevenueChart;