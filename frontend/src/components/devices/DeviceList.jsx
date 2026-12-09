import { useEffect, useState } from 'react';
import { Button, Table, Card, CardBody, CardTitle, Alert } from 'reactstrap';
import { DevicesAPI } from '../../api/devices-api';
import DeviceForm from './DeviceForm';

export default function DeviceList() {
  const [rows,setRows]=useState([]); const [loading,setLoading]=useState(true);
  const [error,setError]=useState(null); const [editing,setEditing]=useState(null);
  const [showNew,setShowNew]=useState(false);

  const load = async () => {
    setLoading(true); setError(null);
    try { setRows(await DevicesAPI.list()); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  useEffect(()=>{ load(); },[]);

  const onDelete = async (id) => { await DevicesAPI.remove(id); await load(); };
  const onSubmitNew = async (dto) => { await DevicesAPI.create(dto); setShowNew(false); await load(); };
  const onSubmitEdit = async (id, dto) => { await DevicesAPI.update(id, dto); setEditing(null); await load(); };

  return (
      <Card className="container-narrow">
        <CardBody>
          <CardTitle tag="h5">Devices</CardTitle>
          {error && <Alert color="danger">{error}</Alert>}
          <div className="mb-2"><Button color="success" onClick={()=>setShowNew(true)}>+ New</Button></div>
          {showNew && <DeviceForm onCancel={()=>setShowNew(false)} onSubmit={onSubmitNew} />}
          {editing && <DeviceForm device={editing} onCancel={()=>setEditing(null)} onSubmit={(dto)=>onSubmitEdit(editing.id,dto)} />}

          {loading ? 'Loading...' : (
              <Table bordered hover>
                <thead><tr><th>Name</th><th>Max Consumption</th><th style={{width:220}}>Actions</th></tr></thead>
                <tbody>
                {rows.map(d=>(
                    <tr key={d.id}>
                      <td>{d.name}</td>
                      <td>{d.maxConsumption}</td>
                      <td>
                        <Button size="sm" color="primary" className="me-2" onClick={()=>setEditing(d)}>Edit</Button>
                        <Button size="sm" color="danger" onClick={()=>onDelete(d.id)}>Delete</Button>
                      </td>
                    </tr>
                ))}
                {rows.length===0 && <tr><td colSpan={3} className="text-center">No devices</td></tr>}
                </tbody>
              </Table>
          )}
        </CardBody>
      </Card>
  );
}
