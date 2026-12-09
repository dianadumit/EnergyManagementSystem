import React, { useState } from "react";
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, BarChart, Bar } from "recharts";
import { MonitoringAPI } from "../../api/monitoring-api";

function EnergyChart({ deviceId }) {

  const [selectedDate, setSelectedDate] = useState("");
  const [data, setData] = useState([]);
  const [chartType, setChartType] = useState("line");

  const handleFetch = async () => {
    if (!selectedDate) return;

    try {
      const response = await MonitoringAPI.getDaily(deviceId, selectedDate);
      console.log("BACKEND RESPONSE:", response);
      setData(
          [...response].sort((a, b) => a.hour - b.hour)
      );

    } catch (err) {
      console.error(err);
    }
  };

  return (
      <div style={{ padding: "20px" }}>
        <h2>Energy consumption for device: {deviceId}</h2>

        <input
            type="date"
            value={selectedDate}
            onChange={(e) => setSelectedDate(e.target.value)}
        />

        <button onClick={handleFetch}>Load Data</button>

        <select value={chartType} onChange={(e) => setChartType(e.target.value)}>
          <option value="line">Line Chart</option>
          <option value="bar">Bar Chart</option>
        </select>

        {data.length === 0 ? (
            <p>No data</p>
        ) : chartType === "line" ? (
            <LineChart width={800} height={400} data={data}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="hour" />
              <YAxis />
              <Tooltip />
              <Line type="monotone" dataKey="consumption" stroke="#8884d8" />
            </LineChart>
        ) : (
            <BarChart width={800} height={400} data={data}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="hour" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="consumption" fill="#82ca9d" />
            </BarChart>
        )}
      </div>
  );
}

export default EnergyChart;
