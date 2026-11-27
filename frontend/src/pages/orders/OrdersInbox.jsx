import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { StatusBadge } from '../../design-system/StatusBadge'
import { Drawer } from '../../design-system/Drawer'
import { useToast } from '../../hooks/useToast'
import { formatMoney, formatDate } from '../../lib/format'
import { Check, X, Plus, AlertCircle } from 'lucide-react'
import { Link } from 'react-router-dom'

export const OrdersInbox = () => {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [selectedOrder, setSelectedOrder] = useState(null)
  const { addToast } = useToast()

  const fetchOrders = async () => {
    setLoading(true)
    try {
      const res = await api.get('/orders')
      setOrders(res.data.content || [])
    } catch (e) {
      console.error(e)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchOrders()
  }, [])

  const handleApprove = async () => {
    try {
      await api.post(`/orders/${selectedOrder.id}/approve`, {})
      addToast('Order successfully approved', 'success')
      setSelectedOrder(null)
      fetchOrders()
    } catch (e) {
      addToast(e.response?.data?.message || 'Approval failed', 'error')
    }
  }

  const handleGenerateInvoice = async () => {
    try {
      const res = await api.post('/invoices', { orderId: selectedOrder.id })
      addToast(`Generated Invoice #${res.data.invoiceNumber}`, 'success')
      setSelectedOrder(null)
      fetchOrders()
    } catch (e) {
      addToast(e.response?.data?.message || 'Invoice generation failed', 'error')
    }
  }

  const columns = [
    { header: 'Order #', accessor: 'id', render: (r) => <span className="font-mono font-medium">#{r.id}</span> },
    { header: 'Date', accessor: 'orderDate', render: (r) => formatDate(r.orderDate) },
    { header: 'Customer', accessor: 'customerName', render: (r) => <span className="font-semibold text-slate-800">{r.customerName}</span> },
    { header: 'Salesman', accessor: 'salesmanName' },
    { header: 'Total Value', accessor: 'totalTaxable', align: 'right', render: (r) => formatMoney(r.totalTaxable) },
    { header: 'Status', accessor: 'status', render: (r) => <StatusBadge status={r.status} /> },
  ]

  return (
    <div>
      <PageHeader
        title="Sales Orders Inbox"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Orders' }]}
        actions={
          <Link
            to="/orders/new"
            className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-primary text-white text-xs font-semibold rounded-md shadow-xs hover:bg-primary-700"
          >
            <Plus className="w-4 h-4" /> New Order
          </Link>
        }
      />

      <DataTable
        columns={columns}
        data={orders}
        loading={loading}
        onRowClick={(order) => setSelectedOrder(order)}
      />

      {/* Order Detail Drawer */}
      <Drawer
        isOpen={!!selectedOrder}
        onClose={() => setSelectedOrder(null)}
        title={selectedOrder ? `Order #${selectedOrder.id} Details` : ''}
      >
        {selectedOrder && (
          <div className="space-y-6 text-sm">
            <div className="bg-slate-50 p-4 rounded-lg border border-border">
              <div className="flex justify-between items-center mb-2">
                <span className="text-xs text-slate-500 uppercase font-semibold">Customer</span>
                <StatusBadge status={selectedOrder.status} />
              </div>
              <div className="font-bold text-slate-900">{selectedOrder.customerName}</div>
              <div className="text-xs text-slate-500">GSTIN: {selectedOrder.customerGstin || 'Unregistered'}</div>
              <div className="text-xs text-slate-500">State Code: {selectedOrder.customerStateCode}</div>
            </div>

            <div>
              <h4 className="font-semibold text-slate-900 text-xs uppercase tracking-wider mb-2">Order Line Items</h4>
              <div className="border border-border rounded-lg divide-y divide-border overflow-hidden">
                {selectedOrder.items?.map((it) => (
                  <div key={it.id} className="p-3 bg-card flex justify-between items-center">
                    <div>
                      <div className="font-medium text-slate-800">{it.productName}</div>
                      <div className="text-xs text-slate-400">
                        {it.orderedQty} {it.unitSymbol} @ {formatMoney(it.unitPrice)}
                      </div>
                      {it.shortageStatus && (
                        <div className="inline-flex items-center gap-1 text-2xs text-rose-600 font-semibold mt-1">
                          <AlertCircle className="w-3 h-3" /> Shortage: Available {it.availableStock} {it.unitSymbol}
                        </div>
                      )}
                    </div>
                    <div className="text-right font-bold text-slate-900 tabular-nums">
                      {formatMoney(it.lineTotal)}
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex justify-between items-center py-2 border-t border-border font-bold">
              <span>Total Taxable Amount</span>
              <span className="text-lg text-primary-600">{formatMoney(selectedOrder.totalTaxable)}</span>
            </div>

            {/* Action Buttons */}
            <div className="space-y-2 pt-4">
              {selectedOrder.status === 'SUBMITTED' && (
                <button
                  onClick={handleApprove}
                  className="w-full flex items-center justify-center gap-2 py-2 px-4 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-md shadow-xs text-xs"
                >
                  <Check className="w-4 h-4" /> Approve Order
                </button>
              )}

              {selectedOrder.status === 'APPROVED' && (
                <button
                  onClick={handleGenerateInvoice}
                  className="w-full flex items-center justify-center gap-2 py-2 px-4 bg-primary hover:bg-primary-700 text-white font-semibold rounded-md shadow-xs text-xs"
                >
                  Generate GST Invoice
                </button>
              )}
            </div>
          </div>
        )}
      </Drawer>
    </div>
  )
}
