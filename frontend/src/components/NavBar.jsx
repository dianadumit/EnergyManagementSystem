import { Navbar, NavbarBrand, Nav, NavItem, NavLink } from 'reactstrap';
import { Link, useNavigate } from 'react-router-dom';
import { isLoggedIn, clearToken, getRole } from '../utils/auth';

export default function NavBar() {
  const navigate = useNavigate();
  const role = getRole();

  return (
      <Navbar color="light" light expand="md" className="mb-3 px-3">
        <NavbarBrand tag={Link} to="/">Energy Management System</NavbarBrand>
        <Nav className="ms-auto" navbar>

          {role === "ADMIN" && (
              <>
                <NavItem><NavLink tag={Link} to="/users">Users</NavLink></NavItem>
                <NavItem><NavLink tag={Link} to="/devices">Devices</NavLink></NavItem>
                <NavItem><NavLink tag={Link} to="/assign">Assignments</NavLink></NavItem>
              </>
          )}

          {role === "CLIENT" && (
              <>
                <NavItem><NavLink tag={Link} to="/client/devices">My Devices</NavLink></NavItem>
                <NavItem>
                  <NavLink tag={Link} to="/client/chat">
                    Support Chat
                  </NavLink>
                </NavItem>
              </>
          )}

          {isLoggedIn()
              ? <NavItem>
                <NavLink role="button"
                         onClick={() => { clearToken(); navigate('/login'); }}>
                  Logout
                </NavLink>
              </NavItem>
              : <NavItem><NavLink tag={Link} to="/login">Login</NavLink></NavItem>
          }
        </Nav>
      </Navbar>
  );
}
