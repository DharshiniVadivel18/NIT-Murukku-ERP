import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { StatusBadge } from '../../design-system/StatusBadge'
import { formatMoney, formatDate } from '../../lib/format'
import { Download, Truck } from 'lucide-react'
import { useToast } from '../../hooks/useToast'

export const InvoiceList = () => {
  const [invoices, setInvoices] = useState([])
  const [loading, setLoading] = useState(true)
  const { addToast } = useToast()

  const fetchInvoices = async () => {
    setLoading(true)
    try {
      const res = await api.get('/invoices')
      setInvoices(res.data.content || [])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchInvoices()
  }, [])

  const handleDispatch = async (id) => {
    try {
      await api.post(`/invoices/${id}/dispatch`)
      addToast('Dispatched successfully & stock deducted', 'success')
      fetchInvoices()
    } catch (e) {
      addToast(e.response?.data?.message || 'Dispatch failed', 'error')
    }
  }

  const downloadPdf = async (id, num) => {
    try {
      const res = await api.get(`/invoices/${id}/pdf`, { responseType: 'blob' })
      const url = window.URL.createObjectURL(new Blob([res.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `${num.replace(/\//g, '_')}.pdf`)
      document.body.appendChild(link)
      link.click()
    } catch (e) {
      addToast('Failed to download PDF', 'error')
    }
  }

  const columns = [
    { header: 'Invoice #', accessor: 'invoiceNumber', render: (r) => <span className="font-mono font-semibold text-primary">{r.invoiceNumber}</span> },
    { header: 'Date', accessor: 'invoiceDate', render: (r) => formatDate(r.invoiceDate) },
    { header: 'Customer', accessor: 'customerName' },
    { header: 'Taxable', accessor: 'taxableAmount', align: 'right', render: (r) => formatMoney(r.taxableAmount) },
    { header: 'GST Total', accessor: 'cgstAmount', align: 'right', render: (r) => formatMoney(r.cgstAmount + r.sgstAmount + r.igstAmount) },
    { header: 'Total (₹)', accessor: 'totalAmount', align: 'right', render: (r) => <span className="font-bold">{formatMoney(r.totalAmount)}</span> },
    {
      header: 'Actions',
      align: 'center',
      render: (r) => (
        <div className="flex items-center justify-center gap-2">
          <button
            onClick={() => downloadPdf(r.id, r.invoiceNumber)}
            title="Download PDF Invoice"
            className="p-1 hover:bg-slate-100 rounded text-slate-600"
          >
            <Download className="w-4 h-4" />
          </button>
          <button
            onClick={() => handleDispatch(r.id)}
            title="Record Dispatch"
            className="p-1 hover:bg-emerald-50 rounded text-emerald-600 font-medium text-xs flex items-center gap-1"
          >
            <Truck className="w-4 h-4" /> Dispatch
          </button>
        </div>
      ),
    },
  ]

  return (
    <div>
      <PageHeader
        title="GST Tax Invoices"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Invoices' }]}
      />
      <DataTable columns={columns} data={invoices} loading={loading} />
    </div>
  )
}
