// import './App.css'

import {BrowserRouter as Router, Navigate, Route, Routes} from 'react-router-dom'
import Button from "@mui/material/Button"
import {useContext, useState} from "react"
import {useEffect} from "react"
import {setCredentials} from "./store/authSlice.js"

import {AuthContext} from "react-oauth2-code-pkce"
import {useDispatch} from "react-redux";
import Box from '@mui/material/Box';
import AppBar from '@mui/material/AppBar';
import Toolbar from '@mui/material/Toolbar';
import Typography from '@mui/material/Typography';
import Container from '@mui/material/Container';
import ActivityForm from './components/ActivityForm.jsx';
import ActivityList from './components/ActivityList.jsx';
import ActivityDetails from './components/ActivityDetails.jsx';

const ActivitiesPage = () => {
  return (
    <>
      <ActivityForm onActivityAdded ={() => window.location.reload()}/>
      <ActivityList />
    </>
  );
}

function App() {
  console.log("App rendered");
 
  const {token, tokenData, logIn, logOut, isAuthenticated} = useContext(AuthContext);
  const dispatch = useDispatch();
  const [authReady, setAuthReady] = useState(false);

useEffect(() => {
   console.log("Redux dispatch token:", token);
   console.log("Redux dispatch tokenData:", tokenData);
  if(token){
    dispatch(setCredentials({token, user: tokenData}));
    setAuthReady(true);
  }
},[token, tokenData, dispatch])

  return (
    <Router>
      {!token ?(
       <Box sx={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '100vh', gap: 2 }}>
         <Typography variant="h4" sx={{ fontWeight: 700, color: 'primary.main' }}>
           Fitness Tracker
         </Typography>
         <Typography variant="body1" color="text.secondary">
           Track your workouts and stay healthy
         </Typography>
         <Button variant="contained" size="large"
           onClick={() => {logIn();}}
           sx={{ mt: 2, px: 5, py: 1.2, fontWeight: 600 }}>
           LOGIN
         </Button>
       </Box>
) : (
  <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
    <AppBar position="static" elevation={1}>
      <Toolbar>
        <Typography variant="h6" sx={{ flexGrow: 1, fontWeight: 700 }}>
          Fitness Tracker
        </Typography>
        <Button color="inherit" variant="outlined" sx={{ borderColor: 'rgba(255,255,255,0.5)' }}
          onClick={() => {logOut()}}>
          Logout
        </Button>
      </Toolbar>
    </AppBar>
    <Container maxWidth="md" sx={{ mt: 4, mb: 4 }}>
      <Routes>
        <Route path="/activities" element={<ActivitiesPage/>}/>
        <Route path="/activities/:id" element={<ActivityDetails/>}/>
        <Route path="/" element={<Navigate to="/activities" replace />}/>
      </Routes>
    </Container>
  </Box>
)}
      
    </Router>
  )
}

export default App;
