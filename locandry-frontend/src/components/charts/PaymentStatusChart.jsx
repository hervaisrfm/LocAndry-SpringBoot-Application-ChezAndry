import React from 'react';
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from 'recharts';

const COLORS  = ['#27ae60', '#f39c12', '#e74c3c'];
const LABELS  = ['Payés', 'En retard', 'Impayés'];

function PaymentStatusChart({ data }) {
  const chartData = [
    { name: 'Payés',     value: data.payes     },
    { name: 'En retard', value: data.en_retard },
    { name: 'Impayés',   value: data.impayes   },
  ].filter(d => d.value > 0);

  return (
    <div className="chart-container">
      <h3>Répartition des paiements</h3>
      <ResponsiveContainer width="100%" height={280}>
        <PieChart>
          <Pie data={chartData} cx="50%" cy="50%"
            innerRadius={55} outerRadius={85}
            paddingAngle={3} dataKey="value"
            label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
            labelLine={false}>
            {chartData.map((_, i) => (
              <Cell key={i} fill={COLORS[i % COLORS.length]} />
            ))}
          </Pie>
          <Tooltip
            formatter={(v, name) => [`${v}`, name]}
            contentStyle={{ borderRadius: 10, border: '1px solid rgba(44,62,80,0.12)', fontSize: 13 }}
          />
          <Legend iconType="circle" iconSize={8}
            formatter={(v) => <span style={{ fontSize: 12, color: '#5a6a7a' }}>{v}</span>} />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}

export default PaymentStatusChart;