import { useEffect, useState } from 'react';
import { Button, Table, Card, CardBody, CardTitle, Alert } from 'reactstrap';
import { UsersAPI } from '../../api/users-api';
import UserForm from './UserForm';
import { AuthAPI } from "../../api/auth-api";
import { Link } from 'react-router-dom';


export default function UserList() {
  const [rows,setRows]=useState([]); const [loading,setLoading]=useState(true);
  const [error,setError]=useState(null); const [editing,setEditing]=useState(null);
  const [showNew,setShowNew]=useState(false);

  const load = async () => {
    setLoading(true); setError(null);
    try { setRows(await UsersAPI.list()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };

  useEffect(()=>{ load(); },[]);

  const onDelete = async (id) => { await UsersAPI.remove(id); await load(); };
  const onSubmitNew = async (dto) => {
    await AuthAPI.register(dto.username, dto.password, dto.email, dto.role);
    setShowNew(false);
    await load();
  };
  const onSubmitEdit = async (id, dto) => { await UsersAPI.update(id, dto); setEditing(null); await load(); };

  return (
      <Card className="container-narrow">
        <CardBody>
          <CardTitle tag="h5">Users</CardTitle>
          {error && <Alert color="danger">{error}</Alert>}
          <div className="mb-2">
            <Button color="success" onClick={()=>setShowNew(true)}>+ New</Button>
          </div>

          {showNew && <UserForm onCancel={()=>setShowNew(false)} onSubmit={onSubmitNew} />}
          {editing && <UserForm user={editing} onCancel={()=>setEditing(null)} onSubmit={(dto)=>onSubmitEdit(editing.id,dto)} />}

          {loading ? 'Loading...' : (
              <Table bordered hover>
                <thead><tr><th>Username</th><th>Email</th><th>Role</th><th style={{width:220}}>Actions</th></tr></thead>
                <tbody>
                {rows.map(u=>(
                    <tr key={u.id}>
                      <td>{u.username}</td>
                      <td>{u.email}</td>
                      <td>{u.role}</td>
                      <td>
                        <Button size="sm" color="primary" className="me-2" onClick={()=>setEditing(u)}>Edit</Button>
                        <Button size="sm" color="danger" onClick={()=>onDelete(u.id)}>Delete</Button>
                        {u.role === "CLIENT" && (
                            <Link
                                to={`/admin/chat/${u.id}`}
                                className="btn btn-sm btn-outline-secondary"
                            >
                              Open Chat
                            </Link>
                        )}
                      </td>
                    </tr>
                ))}
                {rows.length===0 && <tr><td colSpan={5} className="text-center">No users</td></tr>}
                </tbody>
              </Table>
          )}
        </CardBody>
      </Card>
  );
}
