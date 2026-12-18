import { initializeApp } from 'firebase/app';
import { getAuth, GoogleAuthProvider } from 'firebase/auth';

// Datos del proyecto de Firebase, leídos de frontend/.env.local (ver .env.example).
// Identifican al proyecto y no son secretos: quien decide qué se puede hacer es el
// backend, que valida el token en cada pedido.
const config = {
  apiKey:     import.meta.env.VITE_FIREBASE_API_KEY,
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN,
  projectId:  import.meta.env.VITE_FIREBASE_PROJECT_ID,
  appId:      import.meta.env.VITE_FIREBASE_APP_ID,
};

// Sin estos datos la aplicación muestra cómo configurarlos en lugar de fallar.
export const firebaseConfigurado = Object.values(config).every(Boolean);

export const auth = firebaseConfigurado ? getAuth(initializeApp(config)) : null;

export const proveedorGoogle = new GoogleAuthProvider();
// Muestra siempre el selector de cuentas, para poder entrar con otra cuenta de Google.
proveedorGoogle.setCustomParameters({ prompt: 'select_account' });
