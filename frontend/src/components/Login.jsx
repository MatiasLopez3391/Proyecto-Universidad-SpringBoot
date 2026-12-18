import { useSesion } from '../auth/SesionContext';
import { firebaseConfigurado } from '../firebase';

const boton = {
  fontFamily: "'Jost', sans-serif",
  fontSize: '13px', fontWeight: 500,
  letterSpacing: '2px', textTransform: 'uppercase',
  padding: '14px 40px',
  background: 'linear-gradient(135deg, #2c6fad, #4a90d9)',
  color: '#e8f4fd',
  border: '1px solid rgba(107,174,214,0.40)',
  borderRadius: '40px', cursor: 'pointer',
  boxShadow: '0 4px 20px rgba(44,111,173,0.40)',
  transition: 'all 0.20s ease',
  display: 'inline-flex', alignItems: 'center', gap: '12px',
};

const enlace = {
  background: 'none', border: 'none', cursor: 'pointer', padding: 0,
  fontFamily: "'Jost', sans-serif", fontSize: '12px', letterSpacing: '0.5px',
  color: 'rgba(232,244,253,0.65)', textDecoration: 'underline',
};

const texto = {
  fontFamily: "'Jost', sans-serif", fontSize: '13px', letterSpacing: '0.5px',
  color: 'rgba(232,244,253,0.80)', textAlign: 'center', maxWidth: '440px', lineHeight: 1.5,
};

const alerta = {
  ...texto,
  color: '#fde8ec', background: 'rgba(160,64,96,0.30)',
  border: '1px solid rgba(253,232,236,0.25)', borderRadius: '10px', padding: '10px 16px',
};

const levantar = {
  onMouseEnter: e => { e.currentTarget.style.transform = 'translateY(-2px)'; e.currentTarget.style.boxShadow = '0 8px 28px rgba(44,111,173,0.55)'; },
  onMouseLeave: e => { e.currentTarget.style.transform = 'translateY(0)'; e.currentTarget.style.boxShadow = '0 4px 20px rgba(44,111,173,0.40)'; },
};

// Logo de Google en sus colores, como piden sus pautas para el botón de acceso.
function LogoDeGoogle() {
  return (
    <svg width="18" height="18" viewBox="0 0 48 48" aria-hidden="true">
      <path fill="#FFC107" d="M43.6 20.1H42V20H24v8h11.3C33.7 32.7 29.2 36 24 36c-6.6 0-12-5.4-12-12s5.4-12 12-12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 12.9 4 4 12.9 4 24s8.9 20 20 20 20-8.9 20-20c0-1.3-.1-2.6-.4-3.9z"/>
      <path fill="#FF3D00" d="M6.3 14.7l6.6 4.8C14.7 15.1 19 12 24 12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 16.3 4 9.7 8.3 6.3 14.7z"/>
      <path fill="#4CAF50" d="M24 44c5.2 0 9.9-2 13.4-5.2l-6.2-5.2C29.2 35.1 26.7 36 24 36c-5.2 0-9.6-3.3-11.3-7.9l-6.5 5C9.5 39.6 16.2 44 24 44z"/>
      <path fill="#1976D2" d="M43.6 20.1H42V20H24v8h11.3c-.8 2.2-2.2 4.2-4.1 5.6l6.2 5.2C37 39.2 44 34 44 24c0-1.3-.1-2.6-.4-3.9z"/>
    </svg>
  );
}

/**
 * Acceso al sistema en la pantalla de inicio. Sin sesión solo se ve esta pantalla:
 * primero se inicia sesión con Google y después se entra.
 */
export default function Login({ onEnter }) {
  const { usuario, sesion, cargando, error, iniciarSesion, cerrarSesion } = useSesion();

  if (!firebaseConfigurado) {
    return (
      <p style={alerta}>
        Falta configurar el inicio de sesión: copiá <code>frontend/.env.example</code> a{' '}
        <code>frontend/.env.local</code> y completá los datos de tu proyecto de Firebase (ver el README).
      </p>
    );
  }

  if (cargando) return <p style={texto}>Verificando la sesión…</p>;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '16px' }}>
      {error && <p role="alert" style={alerta}>{error}</p>}

      {usuario && sesion ? (
        <>
          <p style={texto}>
            Hola, {sesion.nombre ?? sesion.correo}.{' '}
            {sesion.administrador ? 'Podés consultar y editar los datos.' : 'Tu cuenta puede consultar los datos.'}
          </p>
          <button style={boton} onClick={onEnter} {...levantar}>Ingresar al sistema</button>
          <button style={enlace} onClick={cerrarSesion}>Usar otra cuenta</button>
        </>
      ) : usuario ? (
        <button style={enlace} onClick={cerrarSesion}>Cerrar sesión</button>
      ) : (
        <button style={boton} onClick={iniciarSesion} {...levantar}>
          <span style={{ background: '#fff', borderRadius: '50%', width: '26px', height: '26px',
                         display: 'inline-flex', alignItems: 'center', justifyContent: 'center' }}>
            <LogoDeGoogle />
          </span>
          Continuar con Google
        </button>
      )}
    </div>
  );
}
