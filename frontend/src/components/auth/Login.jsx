import { useState } from 'react';
import { AuthAPI } from '../../api/auth-api';
import { saveLoginData } from '../../utils/auth';
import { useNavigate } from 'react-router-dom';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const navigate = useNavigate();

  const submit = async (e) => {
    e.preventDefault();
    setError(null);

    try {
      const result = await AuthAPI.login(username, password);

      console.log("LOGIN RESPONSE:", result);

      saveLoginData(result.accessToken, result.role, result.userId);

      if (result.role === 'ADMIN')  navigate('/users')
      else navigate('/client/devices');

    } catch (err) {
      console.log("LOGIN ERROR:", err);
      setError('Invalid credentials');
    }
  };

  return (
      <div className="container-narrow mt-5">
        <h3>Login</h3>
        {error && <div className="alert alert-danger">{error}</div>}

        <form onSubmit={submit}>
          <div className="mb-3">
            <label>Username</label>
            <input className="form-control"
                   value={username}
                   onChange={e => setUsername(e.target.value)}
                   required />
          </div>

          <div className="mb-3">
            <label>Password</label>
            <input className="form-control"
                   type="password"
                   value={password}
                   onChange={e => setPassword(e.target.value)}
                   required />
          </div>

          <button className="btn btn-primary" type="submit">Login</button>
        </form>
      </div>
  );
}
