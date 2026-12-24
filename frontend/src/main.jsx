import '@fontsource-variable/archivo/wdth.css';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import App from './App.jsx';
import { AssociateProvider } from './context/AssociateContext.jsx';
import { RoleProvider } from './context/RoleContext.jsx';
import './styles/assessment.css';

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <RoleProvider>
        <AssociateProvider>
          <App />
        </AssociateProvider>
      </RoleProvider>
    </BrowserRouter>
  </StrictMode>,
);
