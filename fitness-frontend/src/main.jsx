import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// import './index.css'
import { Provider} from 'react-redux'
import store from './store/store.js'
import App from './App.jsx'
import { AuthProvider } from "react-oauth2-code-pkce";
import { authConfig } from "./store/authConfig.js";


const root = createRoot(document.getElementById('root'))
root.render(
  <AuthProvider authConfig={authConfig}>
  <Provider store={store}>
    <StrictMode>
      <App />
    </StrictMode>
  </Provider>
  </AuthProvider>
)
