import { format, parseISO } from 'date-fns'

export const formatMoney = (amount) => {
  if (amount === null || amount === undefined) return '₹0.00'
  const num = typeof amount === 'string' ? parseFloat(amount) : amount
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(num)
}

export const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  try {
    const d = typeof dateStr === 'string' ? parseISO(dateStr) : dateStr
    return format(d, 'dd MMM yyyy')
  } catch (e) {
    return dateStr
  }
}

export const formatQty = (qty, unit = '') => {
  if (qty === null || qty === undefined) return `0 ${unit}`
  const num = typeof qty === 'string' ? parseFloat(qty) : qty
  return `${num.toLocaleString('en-IN', { minimumFractionDigits: 0, maximumFractionDigits: 3 })} ${unit}`.trim()
}
