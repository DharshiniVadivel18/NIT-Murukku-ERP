import React from 'react'
import { STATUS_COLORS } from '../lib/constants'

export const StatusBadge = ({ status }) => {
  const style = STATUS_COLORS[status] || 'bg-slate-100 text-slate-700 border-slate-200'
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium border ${style}`}>
      <span className="w-1.5 h-1.5 mr-1.5 rounded-full bg-current opacity-70"></span>
      {status?.replace('_', ' ')}
    </span>
  )
}
