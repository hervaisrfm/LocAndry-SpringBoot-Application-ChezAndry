import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

function OccupancyChart({ data }) {
  return (
    <div className="chart-container">
      <h3>Taux d'occupation</h3>
      <ResponsiveContainer width="100%" height={280}>
        <LineChart data={data} margin={{ top: 4, right: 8, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="rgba(44,62,80,0.07)" />
          <XAxis dataKey="mois" tick={{ fontSize: 12, fill: '#94a3b2' }} axisLine={false} tickLine={false} />
          <YAxis tickFormatter={(v) => `${v}%`} domain={[0, 100]}
            tick={{ fontSize: 12, fill: '#94a3b2' }} axisLine={false} tickLine={false} />
          <Tooltip
            formatter={(v) => [`${v}%`, 'Occupation']}
            contentStyle={{ borderRadius: 10, border: '1px solid rgba(44,62,80,0.12)', fontSize: 13 }}
          />
          <Line type="monotone" dataKey="taux" stroke="#27ae60" strokeWidth={2.5}
            dot={{ r: 3, fill: '#27ae60' }} activeDot={{ r: 5 }} />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}

export default OccupancyChart;