import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { useToast } from '../../hooks/useToast'
import { formatMoney } from '../../lib/format'

export const NewOrder = () => {
  const [customers, setCustomers] = useState([])
  const [products, setProducts] = useState([])
  const [customerId, setCustomerId] = useState('')
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(false)
  const { addToast } = useToast()
  const navigate = useNavigate()

  useEffect(() => {
    const init = async () => {
      const [cRes, pRes] = await Promise.all([api.get('/customers'), api.get('/products')])
      setCustomers(cRes.data.content || [])
      const prods = pRes.data.content || []
      setProducts(prods)
      if (prods.length > 0) {
        setItems([{ productId: prods[0].id, quantity: 150, unitPrice: prods[0].standardSellingPrice }])
      }
    }
    init()
  }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!customerId) {
      addToast('Please select a customer', 'error')
      return
    }
    setLoading(true)
    try {
      const payload = {
        customerId: parseInt(customerId),
        idempotencyKey: 'SO-' + Date.now(),
        items: items.map((it) => ({
          productId: parseInt(it.productId),
          quantity: parseFloat(it.quantity),
          unitPrice: parseFloat(it.unitPrice),
        })),
      }
      const res = await api.post('/orders', payload)
      // Auto-submit
      await api.post(`/orders/${res.data.id}/submit`)
      addToast('Order created & submitted successfully!', 'success')
      navigate('/orders')
    } catch (err) {
      addToast(err.response?.data?.message || 'Failed to place order', 'error')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto">
      <PageHeader
        title="Create New Sales Order"
        breadcrumbs={[{ label: 'Orders', href: '/orders' }, { label: 'New Order' }]}
      />

      <form onSubmit={handleSubmit} className="bg-card p-6 rounded-lg border border-border shadow-card space-y-5">
        <div>
          <label className="block text-xs font-semibold uppercase text-slate-600 mb-1">Select Customer</label>
          <select
            value={customerId}
            onChange={(e) => setCustomerId(e.target.value)}
            required
            className="w-full px-3 py-2 border border-border rounded-md text-sm text-slate-800 bg-white"
          >
            <option value="">-- Choose Customer --</option>
            {customers.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name} ({c.stateCode === '33' ? 'Tamil Nadu' : 'Inter-State'})
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-xs font-semibold uppercase text-slate-600 mb-2">Order Line Items</label>
          {items.map((it, idx) => (
            <div key={idx} className="p-4 border border-border rounded-lg bg-slate-50 space-y-3">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-2xs text-slate-500 font-semibold mb-1">Product</label>
                  <select
                    value={it.productId}
                    onChange={(e) => {
                      const p = products.find((prod) => prod.id === parseInt(e.target.value))
                      const newItems = [...items]
                      newItems[idx] = { ...it, productId: p.id, unitPrice: p.standardSellingPrice }
                      setItems(newItems)
                    }}
                    className="w-full px-3 py-1.5 border border-border rounded text-sm bg-white"
                  >
                    {products.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name}
                      </option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-2xs text-slate-500 font-semibold mb-1">Quantity (Packets)</label>
                  <input
                    type="number"
                    min="1"
                    value={it.quantity}
                    onChange={(e) => {
                      const newItems = [...items]
                      newItems[idx].quantity = e.target.value
                      setItems(newItems)
                    }}
                    className="w-full px-3 py-1.5 border border-border rounded text-sm bg-white"
                  />
                </div>
              </div>
              <div className="text-right text-xs font-semibold text-slate-600">
                Line Total: {formatMoney(it.quantity * it.unitPrice)}
              </div>
            </div>
          ))}
        </div>

        <button
          type="submit"
          disabled={loading}
          className="w-full py-2.5 bg-primary hover:bg-primary-700 text-white font-semibold rounded-md shadow-xs text-sm"
        >
          {loading ? 'Submitting...' : 'Submit Order'}
        </button>
      </form>
    </div>
  )
}
