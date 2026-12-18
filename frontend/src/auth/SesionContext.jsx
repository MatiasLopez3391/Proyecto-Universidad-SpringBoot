import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { onAuthStateChanged, signInWithPopup, signOut } from 'firebase/auth';
import { auth, firebaseConfigurado, proveedorGoogle } from '../firebase';
import { sesionService, SESION_RECHAZADA } from '../services/api';

const SesionContext = createContext(null);

// Mensajes para los errores de Firebase al abrir la ventana de Google.
// Cerrar la ventana no es un error: no se muestra nada.
const ERRORES_DE_LOGIN = {
  'auth/popup-closed-by-user': null,
  'auth/cancelled-popup-request': null,
  'auth/popup-blocked':
    'El navegador bloqueó la ventana de Google. Permití las ventanas emergentes para este sitio y volvé a intentar.',
  'auth/unauthorized-domain':
    'Este dominio no está autorizado en Firebase (Authentication → Configuración → Dominios autorizados).',
  'auth/network-request-failed': 'No hay conexión con Google. Revisá tu conexión y volvé a intentar.',
};

const mensajeDelServidor = (e) => {
  if (!e.response || e.response.status >= 502) return 'No se pudo conectar con el servidor.';
  return e.response.data?.detail ?? 'El servidor no pudo confirmar la sesión.';
};

/**
 * Estado de la sesión para toda la aplicación:
 * - usuario: la cuenta de Google según Firebase (nombre, foto), o null.
 * - sesion:  lo que confirma el backend: {correo, nombre, administrador}, o null.
 * - cargando: true mientras se sabe si hay una sesión abierta.
 * - error:   mensaje para mostrar en la pantalla de inicio, o null.
 */
export function SesionProvider({ children }) {
  const [usuario, setUsuario]   = useState(null);
  const [sesion, setSesion]     = useState(null);
  const [cargando, setCargando] = useState(firebaseConfigurado);
  const [error, setError]       = useState(null);

  // Firebase recuerda la sesión entre visitas y avisa cada vez que cambia.
  useEffect(() => {
    if (!firebaseConfigurado) return undefined;
    return onAuthStateChanged(auth, async (cuenta) => {
      setUsuario(cuenta);
      setSesion(null);
      if (!cuenta) { setCargando(false); return; }
      setCargando(true);
      try {
        setSesion((await sesionService.obtener()).data);
      } catch (e) {
        // Un 401 ya lo resolvió el interceptor (cerrando la sesión); el resto se muestra.
        if (e.response?.status !== 401) setError(mensajeDelServidor(e));
      } finally {
        setCargando(false);
      }
    });
  }, []);

  // El backend rechazó el token aun después de renovarlo: se cierra la sesión.
  useEffect(() => {
    const alRechazar = () => {
      setError('La sesión venció o no es válida. Iniciá sesión de nuevo.');
      signOut(auth);
    };
    window.addEventListener(SESION_RECHAZADA, alRechazar);
    return () => window.removeEventListener(SESION_RECHAZADA, alRechazar);
  }, []);

  const iniciarSesion = useCallback(async () => {
    setError(null);
    try {
      await signInWithPopup(auth, proveedorGoogle);
    } catch (e) {
      setError(e.code in ERRORES_DE_LOGIN ? ERRORES_DE_LOGIN[e.code] : 'No se pudo iniciar sesión con Google.');
    }
  }, []);

  const cerrarSesion = useCallback(() => {
    setError(null);
    return signOut(auth);
  }, []);

  return (
    <SesionContext.Provider value={{ usuario, sesion, cargando, error, iniciarSesion, cerrarSesion }}>
      {children}
    </SesionContext.Provider>
  );
}

export const useSesion = () => useContext(SesionContext);
