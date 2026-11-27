import React, { useEffect, useState } from 'react'
import api from '../../lib/api'
import { PageHeader } from '../../design-system/PageHeader'
import { DataTable } from '../../design-system/DataTable'
import { StatusBadge } from '../../design-system/StatusBadge'
import { formatDate } from '../../lib/format'

export const UserManagement = () => {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchUsers = async () => {
      try {
        const res = await api.get('/users')
        setUsers(res.data.content || [])
      } finally {
        setLoading(false)
      }
    }
    fetchUsers()
  }, [])

  const columns = [
    { header: 'Username', accessor: 'username', render: (r) => <span className="font-mono font-semibold">{r.username}</span> },
    { header: 'Full Name', accessor: 'fullName' },
    { header: 'Email', accessor: 'email' },
    {
      header: 'Assigned Roles',
      accessor: 'roles',
      render: (r) => (
        <div className="flex flex-wrap gap-1">
          {r.roles?.map((role, idx) => (
            <span key={idx} className="px-2 py-0.5 bg-slate-100 text-slate-700 text-2xs font-semibold rounded">
              {role.replace('ROLE_', '')}
            </span>
          ))}
        </div>
      ),
    },
    { header: 'Status', accessor: 'active', render: (r) => <StatusBadge status={r.active ? 'APPROVED' : 'REJECTED'} /> },
  ]

  return (
    <div>
      <PageHeader
        title="User Administration & Roles"
        breadcrumbs={[{ label: 'Home', href: '/dashboard' }, { label: 'Users' }]}
      />
      <DataTable columns={columns} data={users} loading={loading} />
    </div>
  )
}
