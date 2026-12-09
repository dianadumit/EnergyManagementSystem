import { useEffect, useState } from 'react';
import { Button, Form, FormGroup, Label, Input, Row, Col } from 'reactstrap';

export default function DeviceForm({ device, onSubmit, onCancel }) {
  const [name,setName]=useState(''); const [maxConsumption,setMax]=useState('');

  useEffect(()=>{ if(device){ setName(device.name); setMax(device.maxConsumption); }},[device]);

  const submit = (e) => { e.preventDefault(); onSubmit({ name, maxConsumption: Number(maxConsumption) }); };

  return (
      <Form onSubmit={submit} className="mb-3">
        <Row>
          <Col md={6}><FormGroup><Label>Name</Label><Input value={name} onChange={e=>setName(e.target.value)} required /></FormGroup></Col>
          <Col md={6}><FormGroup><Label>Max Consumption</Label><Input type="number" value={maxConsumption} onChange={e=>setMax(e.target.value)} required /></FormGroup></Col>
        </Row>
        <Button color="primary" className="me-2">Save</Button>
        <Button type="button" onClick={onCancel}>Cancel</Button>
      </Form>
  );
}
