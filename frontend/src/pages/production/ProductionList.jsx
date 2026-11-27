import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { StatusBadge } from '../../design-system/StatusBadge'
import { Modal } from '../../design-system/Modal'
import { useToast } from '../../hooks/useToast'
import { formatDate } from '../../lib/format'
import { Plus, CheckCircle2, AlertTriangle } from 'lucide-react'

export const ProductionList = () => {
  const [runs, setRuns] = useState([])
  const [loading, setLoading] = useState(true)
  const [showNewModal, setShowNewModal] = useState(false)
  const [completeRunId, setCompleteRunId] = useState(null)
  const [goodOutput, setGoodOutput] = useState(188)
  const [flourActual, setFlourActual] = useState(40)
  const [oilActual, setOilActual] = useState(10.5)
  const [spiceActual, setSpiceActual] = useState(1.2)
  const [pouchesActual, setPouchesActual] = useState(194)
  const [cartonsActual, setCartonsActual] = useState(9)
  const { addToast } = useToast()

  const fetchRuns = async () => {
    setLoading(true)
    try {
      const res = await api.get('/production')
      setRuns(res.data.content || [])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchRuns()
  }, [])

  const handleStartRun = async () => {
    try {
      await api.post('/production', { bomId: 1, runDate: new Date().toISOString().split('T')[0], plannedBatches: 1 })
      addToast('Production run started', 'success')
      setShowNewModal(false)
      fetchRuns()
    } catch (e) {
      addToast(e.response?.data?.message || 'Failed to start run', 'error')
    }
  }

  const handleComplete = async () => {
    try {
      const payload = {
        goodOutput: parseFloat(goodOutput),
        damagedOutput: 0,
        labourCost: 1200,
        energyCost: 600,
        actualConsumption: [
          { itemType: 'RAW_MATERIAL', itemId: 1, actualQty: parseFloat(flourActual) },
          { itemType: 'RAW_MATERIAL', itemId: 2, actualQty: parseFloat(oilActual) },
          { itemType: 'RAW_MATERIAL', itemId: 3, actualQty: parseFloat(spiceActual) },
          { itemType: 'PACKAGING', itemId: 4, actualQty: parseFloat(pouchesActual) },
          { itemType: 'PACKAGING', itemId: 5, actualQty: parseFloat(cartonsActual) },
        ],
      }
      await api.post(`/production/${completeRunId}/complete`, payload)
      addToast('Production run completed & variance calculated', 'success')
      setCompleteRunId(null)
      fetchRuns()
    } catch (e) {
      addToast(e.response?.data?.message || 'Completion failed', 'error')
    }
  }

  const columns = [
    { header: 'Run #', accessor: 'id', render: (r) => <span className="font-mono">#{r.id}</span> },
    { header: 'Date', accessor: 'runDate', render: (r) => formatDate(r.runDate) },
    { header: 'Product', accessor: 'productName', render: (r) => <span className="font-semibold text-slate-800">{r.productName}</span> },
    { header: 'Planned', accessor: 'plannedOutput', align: 'right', render: (r) => `${r.plannedOutput} pkts` },
    { header: 'Good Output', accessor: 'goodOutput', align: 'right', render: (r) => (r.goodOutput ? `${r.goodOutput} pkts` : '-') },
    {
      header: 'Yield Variance',
      accessor: 'yieldPct',
      align: 'right',
      render: (r) => (
        r.yieldPct !== null ? (
          <span className={`font-bold tabular-nums ${r.isYieldFlagged ? 'text-rose-600' : 'text-slate-800'}`}>
            {r.yieldPct}% {r.isYieldFlagged && '⚠'}
          </span>
        ) : '-'
      ),
    },
    { header: 'Status', accessor: 'status', render: (r) => <StatusBadge status={r.status} /> },
    {
      header: 'Action',
      align: 'center',
      render: (r) =>
        r.status === 'IN_PROGRESS' && (
          <button
            onClick={() => setCompleteRunId(r.id)}
            className="px-2 py-1 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-semibold rounded flex items-center gap-1 mx-auto"
          >
            <CheckCircle2 className="w-3.5 h-3.5" /> Complete
          </button>
        ),
    },
  ]

  return (
    <div>
      <PageHeader
        title="Production Runs & Batch Formulations"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Production' }]}
        actions={
          <button
            onClick={() => setShowNewModal(true)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-primary text-white text-xs font-semibold rounded-md shadow-xs hover:bg-primary-700"
          >
            <Plus className="w-4 h-4" /> Start Run
          </button>
        }
      />

      <DataTable columns={columns} data={runs} loading={loading} />

      {/* Start Run Modal */}
      <Modal
        isOpen={showNewModal}
        onClose={() => setShowNewModal(false)}
        title="Start 1 Batch of Murukku 200g (BOM v1)"
        footer={
          <button onClick={handleStartRun} className="px-4 py-2 bg-primary text-white text-xs font-semibold rounded">
            Confirm & Start
          </button>
        }
      >
        <p className="text-sm text-slate-600">
          This will initialize a new batch run referencing current recipe: 40kg Flour, 10L Oil, 1.2kg Spice, 200 Pouches, 10 Cartons.
          Planned output: 200 packets.
        </p>
      </Modal>

      {/* Complete Run Benchmark Form Modal */}
      <Modal
        isOpen={!!completeRunId}
        onClose={() => setCompleteRunId(null)}
        title={`Complete Run #${completeRunId} (Actual Consumption)`}
        footer={
          <button onClick={handleComplete} className="px-4 py-2 bg-emerald-600 text-white text-xs font-semibold rounded">
            Post Actuals & Calculate Variance
          </button>
        }
      >
        <div className="space-y-3 text-sm">
          <div>
            <label className="block text-2xs font-semibold text-slate-500 uppercase">Good Output Packets</label>
            <input
              type="number"
              value={goodOutput}
              onChange={(e) => setGoodOutput(e.target.value)}
              className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
            />
          </div>
          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-2xs font-semibold text-slate-500 uppercase">Flour Actual (kg)</label>
              <input
                type="number"
                step="0.1"
                value={flourActual}
                onChange={(e) => setFlourActual(e.target.value)}
                className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
              />
            </div>
            <div>
              <label className="block text-2xs font-semibold text-slate-500 uppercase">Oil Actual (L) - Expect +5%</label>
              <input
                type="number"
                step="0.1"
                value={oilActual}
                onChange={(e) => setOilActual(e.target.value)}
                className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
              />
            </div>
          </div>
          <div className="grid grid-cols-3 gap-2">
            <div>
              <label className="block text-2xs font-semibold text-slate-500 uppercase">Spice (kg)</label>
              <input
                type="number"
                step="0.1"
                value={spiceActual}
                onChange={(e) => setSpiceActual(e.target.value)}
                className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
              />
            </div>
            <div>
              <label className="block text-2xs font-semibold text-slate-500 uppercase">Pouches (188+6)</label>
              <input
                type="number"
                value={pouchesActual}
                onChange={(e) => setPouchesActual(e.target.value)}
                className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
              />
            </div>
            <div>
              <label className="block text-2xs font-semibold text-slate-500 uppercase">Cartons Used</label>
              <input
                type="number"
                value={cartonsActual}
                onChange={(e) => setCartonsActual(e.target.value)}
                className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
              />
            </div>
          </div>
        </div>
      </Modal>
    </div>
  )
}
