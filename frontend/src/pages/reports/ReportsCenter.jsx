import React, { useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { formatMoney, formatDate } from '../../lib/format'
import { FileSpreadsheet, Download, FileText } from 'lucide-react'
import { useToast } from '../../hooks/useToast'

export const ReportsCenter = () => {
  const [activeReport, setActiveReport] = useState('sales')
  const [data, setData] = useState([])
  const [loading, setLoading] = useState(false)
  const { addToast } = useToast()

  const loadReport = async (type) => {
    setActiveReport(type)
    setLoading(true)
    try {
      if (type === 'sales') {
        const res = await api.get('/reports/sales-register')
        setData(res.data)
      } else if (type === 'gst') {
        const res = await api.get('/reports/gst-summary')
        setData(res.data)
      } else if (type === 'variance') {
        const res = await api.get('/reports/variance')
        setData(res.data)
      }
    } finally {
      setLoading(false)
    }
  }

  React.useEffect(() => {
    loadReport('sales')
  }, [])

  const downloadExport = async (format) => {
    try {
      const endpoint = activeReport === 'sales' ? '/reports/sales-register' : '/reports/sales-register'
      const res = await api.get(`${endpoint}?format=${format}`, { responseType: 'blob' })
      const url = window.URL.createObjectURL(new Blob([res.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', `${activeReport}-report.${format === 'excel' ? 'xlsx' : 'csv'}`)
      document.body.appendChild(link)
      link.click()
      addToast(`Downloaded ${format.toUpperCase()} successfully`, 'success')
    } catch (e) {
      addToast('Download failed', 'error')
    }
  }

  return (
    <div>
      <PageHeader
        title="Audit & Statutory Reports Center"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Reports' }]}
        actions={
          <div className="flex gap-2">
            <button
              onClick={() => downloadExport('excel')}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-emerald-700 text-white text-xs font-semibold rounded shadow-xs hover:bg-emerald-800"
            >
              <FileSpreadsheet className="w-4 h-4" /> Export Excel
            </button>
            <button
              onClick={() => downloadExport('csv')}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-slate-700 text-white text-xs font-semibold rounded shadow-xs hover:bg-slate-800"
            >
              <FileText className="w-4 h-4" /> Export CSV
            </button>
          </div>
        }
      />

      <div className="flex gap-2 mb-4 border-b border-border pb-2">
        <button
          onClick={() => loadReport('sales')}
          className={`px-3 py-1.5 text-xs font-semibold rounded ${activeReport === 'sales' ? 'bg-primary text-white' : 'hover:bg-slate-100 text-slate-600'}`}
        >
          Sales Register
        </button>
        <button
          onClick={() => loadReport('gst')}
          className={`px-3 py-1.5 text-xs font-semibold rounded ${activeReport === 'gst' ? 'bg-primary text-white' : 'hover:bg-slate-100 text-slate-600'}`}
        >
          GST Outward Summary
        </button>
        <button
          onClick={() => loadReport('variance')}
          className={`px-3 py-1.5 text-xs font-semibold rounded ${activeReport === 'variance' ? 'bg-primary text-white' : 'hover:bg-slate-100 text-slate-600'}`}
        >
          Production Variance (&gt;3%)
        </button>
      </div>

      {activeReport === 'sales' && (
        <DataTable
          columns={[
            { header: 'Invoice #', accessor: 'invoiceNumber' },
            { header: 'Date', accessor: 'invoiceDate', render: (r) => formatDate(r.invoiceDate) },
            { header: 'Customer', accessor: 'customerName' },
            { header: 'Taxable', accessor: 'taxableAmount', align: 'right', render: (r) => formatMoney(r.taxableAmount) },
            { header: 'CGST', accessor: 'cgstAmount', align: 'right', render: (r) => formatMoney(r.cgstAmount) },
            { header: 'SGST', accessor: 'sgstAmount', align: 'right', render: (r) => formatMoney(r.sgstAmount) },
            { header: 'Total (₹)', accessor: 'totalAmount', align: 'right', render: (r) => formatMoney(r.totalAmount) },
          ]}
          data={data}
          loading={loading}
        />
      )}

      {activeReport === 'variance' && (
        <DataTable
          columns={[
            { header: 'Run #', accessor: 'runId' },
            { header: 'Date', accessor: 'runDate', render: (r) => formatDate(r.runDate) },
            { header: 'Material', accessor: 'materialName' },
            { header: 'Standard', accessor: 'standardQty', align: 'right' },
            { header: 'Actual', accessor: 'actualQty', align: 'right' },
            {
              header: 'Variance %',
              accessor: 'variancePct',
              align: 'right',
              render: (r) => (
                <span className={`font-bold ${r.isFlagged ? 'text-rose-600' : 'text-slate-800'}`}>
                  {r.variancePct}% {r.isFlagged ? 'FLAGGED' : 'OK'}
                </span>
              ),
            },
          ]}
          data={data}
          loading={loading}
        />
      )}
    </div>
  )
}
