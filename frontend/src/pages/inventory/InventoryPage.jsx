import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { StatusBadge } from '../../design-system/StatusBadge'
import { Modal } from '../../design-system/Modal'
import { useToast } from '../../hooks/useToast'
import { formatDate } from '../../lib/format'
import { AlertCircle, History } from 'lucide-react'

export const InventoryPage = () => {
  const [balances, setBalances] = useState([])
  const [loading, setLoading] = useState(true)
  const [activeTab, setActiveTab] = useState('ALL')
  const [ledgerItem, setLedgerItem] = useState(null)
  const [ledgerData, setLedgerData] = useState([])
  const [ledgerLoading, setLedgerLoading] = useState(false)

  const fetchBalances = async () => {
    setLoading(true)
    try {
      const res = await api.get('/inventory/balances')
      setBalances(res.data)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchBalances()
  }, [])

  const openLedger = async (item) => {
    setLedgerItem(item)
    setLedgerLoading(true)
    try {
      const res = await api.get(`/reports/stock-ledger?itemType=${item.itemType}&itemId=${item.itemId}`)
      setLedgerData(res.data)
    } finally {
      setLedgerLoading(false)
    }
  }

  const filtered = activeTab === 'ALL'
    ? balances
    : balances.filter((b) => b.itemType === activeTab)

  const columns = [
    { header: 'SKU', accessor: 'sku', render: (r) => <span className="font-mono">{r.sku}</span> },
    { header: 'Item Description', accessor: 'name', render: (r) => <span className="font-semibold text-slate-800">{r.name}</span> },
    { header: 'Category', accessor: 'itemType', render: (r) => r.itemType?.replace('_', ' ') },
    {
      header: 'Current Stock',
      accessor: 'balance',
      align: 'right',
      render: (r) => (
        <span className={`font-bold tabular-nums ${r.isLowStock ? 'text-rose-600' : 'text-slate-900'}`}>
          {r.balance} {r.unitSymbol}
        </span>
      ),
    },
    {
      header: 'Status',
      align: 'center',
      render: (r) => (
        r.isLowStock ? (
          <span className="inline-flex items-center gap-1 text-xs text-rose-600 bg-rose-50 px-2 py-0.5 rounded font-semibold">
            <AlertCircle className="w-3 h-3" /> Low Stock
          </span>
        ) : (
          <span className="text-xs text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded font-medium">Optimal</span>
        )
      ),
    },
    {
      header: 'Ledger',
      align: 'center',
      render: (r) => (
        <button
          onClick={() => openLedger(r)}
          className="p-1 hover:bg-slate-100 rounded text-slate-500 hover:text-primary flex items-center gap-1 text-xs mx-auto"
        >
          <History className="w-3.5 h-3.5" /> Drilldown
        </button>
      ),
    },
  ]

  const ledgerColumns = [
    { header: 'Date', accessor: 'txnDate', render: (r) => formatDate(r.txnDate) },
    { header: 'Type', accessor: 'txnType' },
    { header: 'Source', accessor: 'sourceDocType', render: (r) => `${r.sourceDocType || ''} #${r.sourceDocId || ''}` },
    { header: 'Qty In', accessor: 'quantityIn', align: 'right', render: (r) => (r.quantityIn > 0 ? `+${r.quantityIn}` : '-') },
    { header: 'Qty Out', accessor: 'quantityOut', align: 'right', render: (r) => (r.quantityOut > 0 ? `-${r.quantityOut}` : '-') },
    { header: 'Running Bal', accessor: 'runningBalance', align: 'right', render: (r) => <span className="font-bold">{r.runningBalance}</span> },
  ]

  return (
    <div>
      <PageHeader
        title="Inventory & Stock Ledger"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Inventory' }]}
      />

      {/* Filter Tabs */}
      <div className="flex gap-2 mb-4 border-b border-border pb-2">
        {['ALL', 'RAW_MATERIAL', 'PACKAGING', 'FINISHED_GOOD'].map((tab) => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`px-3 py-1.5 text-xs font-semibold rounded-md transition-colors ${
              activeTab === tab ? 'bg-primary text-white' : 'text-slate-600 hover:bg-slate-100'
            }`}
          >
            {tab.replace('_', ' ')}
          </button>
        ))}
      </div>

      <DataTable columns={columns} data={filtered} loading={loading} />

      {/* Ledger Drilldown Modal */}
      <Modal
        isOpen={!!ledgerItem}
        onClose={() => setLedgerItem(null)}
        title={`Audit Stock Ledger — ${ledgerItem?.name} (${ledgerItem?.sku})`}
        maxWidth="max-w-3xl"
      >
        <DataTable columns={ledgerColumns} data={ledgerData} loading={ledgerLoading} />
      </Modal>
    </div>
  )
}
