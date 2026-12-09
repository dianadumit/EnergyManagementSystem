import { useEffect, useState } from 'react';
import { Table, Card, CardBody, CardTitle, Alert } from 'reactstrap';
import { AssignmentsAPI } from '../../api/assignments-api';
import { DevicesAPI } from '../../api/devices-api';
import { getUserId } from '../../utils/auth';
import { Link } from "react-router-dom";

import { connectToAlerts, disconnectWS } from '../../utils/websocket';
import { toast } from 'react-toastify';


export default function ClientDevices() {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        const userId = getUserId();
        const links = await AssignmentsAPI.listByUser(userId);
        const allDevices = await DevicesAPI.list();

        const mapped = links
        .map(link => allDevices.find(d => d.id === link.deviceId))
        .filter(Boolean);

        setRows(mapped);
      } catch (e) {
        setError(e.message);
      }
    })();
  }, []);

  useEffect(() => {
    const userId = getUserId();
    console.log("Connecting WS from ClientDevices for user:", userId);

    connectToAlerts(userId, (alert) => {
      console.log("ALERT RECEIVED IN CLIENT DEVICES:", alert);

      toast.error(
          `Overconsumption!
Device ${alert.deviceId}
${alert.value} > ${alert.limit}`,
          {
            autoClose: false,
            closeOnClick: true
          }
      );
    });

    return () => {
      disconnectWS();
    };
  }, []);

  return (
      <Card className="container-narrow">
        <CardBody>
          <CardTitle tag="h5">My Devices</CardTitle>
          {error && <Alert color="danger">{error}</Alert>}

          <Table bordered hover>
            <thead>
            <tr>
              <th>Name</th>
              <th>Max Consumption</th>
              <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            {rows.map(d => (
                <tr key={d.id}>
                  <td>{d.name}</td>
                  <td>{d.maxConsumption}</td>
                  <td>
                    <Link
                        to={`/energy/${d.id}`}
                        className="btn btn-sm btn-primary"
                    >
                      View Consumption
                    </Link>
                  </td>
                </tr>
            ))}
            {rows.length === 0 && (
                <tr>
                  <td colSpan={3} className="text-center">No devices assigned
                  </td>
                </tr>
            )}
            </tbody>
          </Table>
        </CardBody>
      </Card>
  );
}
