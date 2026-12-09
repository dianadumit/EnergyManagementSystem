import { useEffect, useState } from 'react';
import { Button, Form, FormGroup, Label, Input, Row, Col } from 'reactstrap';

export default function UserForm({ user, onSubmit, onCancel }) {
  const [username,setUsername]=useState(''); const [email,setEmail]=useState('');
  const [role,setRole]=useState('CLIENT'); const [password,setPassword]=useState('');

  useEffect(()=>{
    if(user){ setUsername(user.username); setEmail(user.email||''); setRole(user.role||'CLIENT'); }
  },[user]);

  const submit = (e) => {
    e.preventDefault();
    const payload = { username, email, role };
    if(!user) payload.password = password;
    onSubmit(payload);
  };

  return (
      <Form onSubmit={submit} className="mb-3">
        <Row>
          <Col md={3}><FormGroup><Label>Username</Label><Input value={username} onChange={e=>setUsername(e.target.value)} required /></FormGroup></Col>
          <Col md={4}><FormGroup><Label>Email</Label><Input type="email" value={email} onChange={e=>setEmail(e.target.value)} /></FormGroup></Col>
          <Col md={3}><FormGroup><Label>Role</Label>
            <Input type="select" value={role} onChange={e=>setRole(e.target.value)}>
              <option>ADMIN</option><option>CLIENT</option>
            </Input>
          </FormGroup></Col>
          {!user && <Col md={2}><FormGroup><Label>Password</Label><Input type="password" value={password} onChange={e=>setPassword(e.target.value)} required /></FormGroup></Col>}
        </Row>
        <Button color="primary" className="me-2">Save</Button>
        <Button type="button" onClick={onCancel}>Cancel</Button>
      </Form>
  );
}
