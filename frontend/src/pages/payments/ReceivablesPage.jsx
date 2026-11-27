import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { Modal } from '../../design-system/Modal'
import { formatMoney, formatDate } from '../../lib/format'
import { PlusCircle } from 'lucide-react'
import { useToast } from '../../hooks/useToast'

export const ReceivablesPage = () => {
  const [customers, setCustomers] = useState([])
  const [selectedCust, setSelectedCust] = useState(null)
  const [outstanding, setOutstanding] = useState([])
  const [showPayModal, setShowPayModal] = useState(false)
  const [payAmount, setPayAmount] = useState('4000.00')
  const { addToast } = useToast()

  const fetchCustomers = async () => {
    const res = await api.get('/customers')
    setCustomers(res.data.content || [])
    if (res.data.content?.length > 0) {
      loadCustomerOutstanding(res.data.content[0].id)
    }
  }

  const loadCustomerOutstanding = async (id) => {
    setSelectedCust(id)
    const res = await api.get(`/payments/outstanding/${id}`)
    setOutstanding(res.data)
  }

  useEffect(() => {
    fetchCustomers()
  }, [])

  const handleRecordPayment = async () => {
    try {
      const inv = outstanding[0]
      if (!inv) return
      await api.post('/payments', {
        customerId: selectedCust,
        paymentDate: new Date().toISOString().split('T')[0],
        amount: parseFloat(payAmount),
        mode: 'NEFT',
        reference: 'UTR-' + Date.now(),
        allocations: [{ invoiceId: inv.invoiceId, allocatedAmount: parseFloat(payAmount) }],
      })
      addToast('Payment recorded successfully', 'success')
      setShowPayModal(false)
      loadCustomerOutstanding(selectedCust)
    } catch (e) {
      addToast(e.response?.data?.message || 'Payment recording failed', 'error')
    }
  }

  const columns = [
    { header: 'Invoice #', accessor: 'invoiceNumber' },
    { header: 'Invoice Date', accessor: 'invoiceDate', render: (r) => formatDate(r.invoiceDate) },
    { header: 'Invoice Total', accessor: 'invoiceTotal', align: 'right', render: (r) => formatMoney(r.invoiceTotal) },
    { header: 'Paid Amount', accessor: 'paidAmount', align: 'right', render: (r) => formatMoney(r.paidAmount) },
    {
      header: 'Outstanding Balance',
      accessor: 'outstandingAmount',
      align: 'right',
      render: (r) => <span className="font-bold text-rose-600">{formatMoney(r.outstandingAmount)}</span>,
    },
    {
      header: 'Ageing Bucket',
      accessor: 'ageingBucket',
      align: 'center',
      render: (r) => <span className="px-2 py-0.5 bg-amber-50 text-amber-800 text-xs font-semibold rounded">{r.ageingBucket} Days</span>,
    },
  ]

  return (
    <div>
      <PageHeader
        title="Receivables & Customer Ageing"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Receivables' }]}
        actions={
          <button
            onClick={() => setShowPayModal(true)}
            className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-primary text-white text-xs font-semibold rounded shadow-xs hover:bg-primary-700"
          >
            <PlusCircle className="w-4 h-4" /> Record Payment
          </button>
        }
      />

      <div className="mb-4">
        <label className="text-xs font-semibold text-slate-500 uppercase mr-2">Select Customer:</label>
        <select
          value={selectedCust || ''}
          onChange={(e) => loadCustomerOutstanding(parseInt(e.target.value))}
          className="px-3 py-1.5 border border-border rounded text-sm bg-white"
        >
          {customers.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
      </div>

      <DataTable columns={columns} data={outstanding} />

      {/* Record Payment Modal */}
      <Modal
        isOpen={showPayModal}
        onClose={() => setShowPayModal(false)}
        title="Record Customer Receipt"
        footer={
          <button onClick={handleRecordPayment} className="px-4 py-2 bg-emerald-600 text-white text-xs font-semibold rounded">
            Post Payment
          </button>
        }
      >
        <div className="space-y-3 text-sm">
          <div>
            <label className="block text-2xs font-semibold text-slate-500 uppercase">Amount (₹)</label>
            <input
              type="number"
              value={payAmount}
              onChange={(e) => setPayAmount(e.target.value)}
              className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1"
            />
          </div>
          <div>
            <label className="block text-2xs font-semibold text-slate-500 uppercase">Payment Mode</label>
            <select className="w-full px-3 py-1.5 border border-border rounded text-sm mt-1 bg-white">
              <option value="NEFT">NEFT / RTGS</option>
              <option value="UPI">UPI</option>
              <option value="CHEQUE">Cheque</option>
              <option value="CASH">Cash</option>
            </select>
          </div>
        </div>
      </Modal>
    </div>
  )
}
