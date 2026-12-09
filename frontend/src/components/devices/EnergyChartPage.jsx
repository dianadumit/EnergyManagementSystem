import { useParams } from "react-router-dom";
import EnergyChart from "./EnergyChart";

export default function EnergyChartPage() {
  const { deviceId } = useParams();
  return <EnergyChart deviceId={deviceId} />;
}
