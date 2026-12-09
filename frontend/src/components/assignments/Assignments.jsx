import { useEffect, useState } from 'react';
import { Card, CardBody, CardTitle, Row, Col, Button, Table, Alert, Input, FormGroup, Label } from 'reactstrap';
import { UsersAPI } from '../../api/users-api';
import { DevicesAPI } from '../../api/devices-api';
import { AssignmentsAPI } from '../../api/assignments-api';

export default function Assignments() {
  const [users, setUsers] = useState([]);
  const [devices, setDevices] = useState([]);
  const [selectedUser, setSelectedUser] = useState('');
  const [userDevices, setUserDevices] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        setUsers(await UsersAPI.list());
        setDevices(await DevicesAPI.list());
      } catch (e) {
        setError(e.message);
      }
    })();
  }, []);

  const loadUserDevices = async (userId) => {
    if (!userId) {
      setUserDevices([]);
      return;
    }
    try {
      const links = await AssignmentsAPI.listByUser(userId);

      const mapped = links
      .map(link => {
        const dev = devices.find(d => d.id === link.deviceId);
        if (!dev) return null;
        return {
          deviceId: link.deviceId,
          name: dev.name
        };
      })
      .filter(Boolean);

      setUserDevices(mapped);
    } catch (e) {
      setError(e.message);
    }
  };

  const onAssign = async (deviceId) => {
    await AssignmentsAPI.link(selectedUser, deviceId);
    await loadUserDevices(selectedUser);
  };

  const onUnassign = async (deviceId) => {
    await AssignmentsAPI.unlink(selectedUser, deviceId);
    await loadUserDevices(selectedUser);
  };

  return (
      <Card className="container-narrow">
        <CardBody>
          <CardTitle tag="h5">Assign devices to users</CardTitle>
          {error && <Alert color="danger">{error}</Alert>}

          <Row className="mb-3">
            <Col md={6}>
              <FormGroup>
                <Label>Select user</Label>
                <Input
                    type="select"
                    value={selectedUser}
                    onChange={e => { setSelectedUser(e.target.value); loadUserDevices(e.target.value); }}
                >
                  <option value="">-- choose --</option>
                  {users.map(u => <option key={u.id} value={u.id}>{u.username}</option>)}
                </Input>
              </FormGroup>
            </Col>
          </Row>

          {selectedUser && (
              <Row>
                <Col md={6}>
                  <h6>All devices</h6>
                  <Table bordered size="sm">
                    <tbody>
                    {devices.map(d => (
                        <tr key={d.id}>
                          <td>{d.name}</td>
                          <td style={{ width: 120 }}>
                            <Button size="sm" onClick={() => onAssign(d.id)}>Assign</Button>
                          </td>
                        </tr>
                    ))}
                    </tbody>
                  </Table>
                </Col>

                <Col md={6}>
                  <h6>Assigned to user</h6>
                  <Table bordered size="sm">
                    <tbody>
                    {userDevices.map(item => (
                        <tr key={item.deviceId}>
                          <td>{item.name}</td>
                          <td style={{ width: 120 }}>
                            <Button size="sm" color="danger" onClick={() => onUnassign(item.deviceId)}>Remove</Button>
                          </td>
                        </tr>
                    ))}
                    </tbody>
                  </Table>
                </Col>
              </Row>
          )}
        </CardBody>
      </Card>
  );
}
