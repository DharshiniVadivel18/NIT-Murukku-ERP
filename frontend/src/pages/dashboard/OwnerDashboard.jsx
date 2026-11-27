import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { KpiCard } from '../../design-system/KpiCard'
import { formatMoney } from '../../lib/format'
import { ShoppingBag, TrendingUp, AlertTriangle, Layers, DollarSign, Activity } from 'lucide-react'
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer, BarChart, Bar } from 'recharts'

export const OwnerDashboard = () => {
  const [kpis, setKpis] = useState(null)
  const [trend, setTrend] = useState([])
  const [stock, setStock] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [kpiRes, trendRes, stockRes] = await Promise.all([
          api.get('/dashboard/kpis'),
          api.get('/dashboard/revenue-trend'),
          api.get('/inventory/balances'),
        ])
        setKpis(kpiRes.data)
        setTrend(trendRes.data)
        setStock(stockRes.data)
      } catch (err) {
        console.error(err)
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [])

  return (
    <div>
      <PageHeader
        title="Owner Executive Dashboard"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Executive Overview' }]}
      />

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <KpiCard
          title="Revenue (MTD)"
          value={formatMoney(kpis?.revenueMtd || 0)}
          subtitle="Current month GST billing"
          icon={TrendingUp}
        />
        <KpiCard
          title="Total Outstanding"
          value={formatMoney(kpis?.outstandingTotal || 0)}
          subtitle="Accounts receivable"
          icon={DollarSign}
        />
        <KpiCard
          title="Cost / Packet (Last Run)"
          value={formatMoney(kpis?.costPerPacketLastRun || 38.42)}
          subtitle="Target selling price ₹50.00"
          icon={Activity}
        />
        <KpiCard
          title="Low Stock Alerts"
          value={kpis?.lowStockCount || 0}
          subtitle={`${kpis?.flaggedVariancesCount || 0} production variances flagged`}
          icon={AlertTriangle}
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-8">
        {/* Revenue Trend Area Chart */}
        <div className="lg:col-span-2 bg-card p-5 rounded-lg border border-border shadow-card">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-semibold text-slate-900 text-sm">Monthly Revenue Trend</h3>
            <span className="text-2xs text-slate-400 font-medium">Last 6 Months (₹)</span>
          </div>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={trend} margin={{ top: 10, right: 10, left: 0, bottom: 0 }}>
                <defs>
                  <linearGradient id="colorRev" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#4F46E5" stopOpacity={0.4} />
                    <stop offset="95%" stopColor="#4F46E5" stopOpacity={0.0} />
                  </linearGradient>
                </defs>
                <XAxis dataKey="month" stroke="#94A3B8" fontSize={11} tickLine={false} />
                <YAxis stroke="#94A3B8" fontSize={11} tickLine={false} tickFormatter={(v) => `₹${v / 1000}k`} />
                <Tooltip
                  formatter={(value) => [formatMoney(value), 'Revenue']}
                  contentStyle={{ backgroundColor: '#1E293B', color: '#fff', borderRadius: '6px', border: 'none' }}
                />
                <Area type="monotone" dataKey="revenue" stroke="#4F46E5" strokeWidth={2} fill="url(#colorRev)" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Stock Health Bar List */}
        <div className="bg-card p-5 rounded-lg border border-border shadow-card flex flex-col">
          <h3 className="font-semibold text-slate-900 text-sm mb-4">Real-Time Stock Health</h3>
          <div className="space-y-3.5 flex-1 overflow-y-auto">
            {stock.slice(0, 6).map((item, idx) => (
              <div key={idx} className="flex items-center justify-between text-xs">
                <div>
                  <div className="font-medium text-slate-800">{item.name || item.sku}</div>
                  <div className="text-slate-400">{item.itemType?.replace('_', ' ')}</div>
                </div>
                <div className="text-right">
                  <span className={`font-bold tabular-nums ${item.isLowStock ? 'text-rose-600' : 'text-slate-800'}`}>
                    {item.balance} {item.unitSymbol}
                  </span>
                  {item.isLowStock && <div className="text-2xs text-rose-500 font-semibold">BELOW REORDER</div>}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
