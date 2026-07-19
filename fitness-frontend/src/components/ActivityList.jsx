import React, {useEffect, useState} from "react";
import { useNavigate } from "react-router-dom";
import { Grid, Typography, Card, CardContent, CardActionArea, Chip, Box } from '@mui/material'
import { getActivities } from '../services/api';

const ACTIVITY_COLORS = {
  RUNNING: '#e53935',
  WALKING: '#43a047',
  CYCLING: '#1e88e5',
  SWIMMING: '#00acc1',
  WEIGHT_TRAINING: '#8e24aa',
  YOGA: '#fdd835',
  HIIT: '#ff6d00',
  CARDIO: '#ec407a',
  STRETCHING: '#26a69a',
  LEG_TRAINING: '#5c6bc0',
  CHEST_TRAINING: '#ab47bc',
  BACK_TRAINING: '#7e57c2',
  OTHER: '#78909c'
};

const ActivityList = () => {

  const [activities, setActivities] = useState([]);
  const navigate = useNavigate();
  const fetchActivities = async()=>{
    try{
      const response = await getActivities();
      setActivities(response.data);
    }catch(error){
      console.error(error);
    };
  }
  
  useEffect(()=>{
    fetchActivities();  
  },[]);

  return (
    <Box sx={{ mt: 2 }}>
      <Typography variant="h5" gutterBottom sx={{ fontWeight: 600, color: 'primary.main' }}>
        Your Activities
      </Typography>
      <Grid container spacing={2}>
        {activities.map((activity, index) => (
          <Grid item xs={12} sm={6} md={4} key={index}>
            <Card sx={{ borderRadius: 2, transition: '0.2s', '&:hover': { transform: 'translateY(-2px)', boxShadow: 4 } }}>
              <CardActionArea onClick={() => navigate(`/activities/${activity.id}`)}>
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 1 }}>
                    <Typography variant="h6" sx={{ fontWeight: 600 }}>
                      {activity.type}
                    </Typography>
                    <Chip
                      label={activity.type}
                      size="small"
                      sx={{
                        backgroundColor: ACTIVITY_COLORS[activity.type] || '#78909c',
                        color: '#fff',
                        fontWeight: 600,
                        fontSize: '0.7rem'
                      }}
                    />
                  </Box>
                  <Typography variant="body2" color="text.secondary">
                    Duration: {activity.duration} min
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    Calories: {activity.caloriesBurned}
                  </Typography>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
};

export default ActivityList;