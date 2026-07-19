import React, { useState } from 'react';
import {Box, Button, FormControl, InputLabel, MenuItem, Select, TextField, Paper, Typography} from '@mui/material'
import { addActivity } from '../services/api';

const ACTIVITY_TYPES = [
  { value: "RUNNING", label: "Running" },
  { value: "WALKING", label: "Walking" },
  { value: "CYCLING", label: "Cycling" },
  { value: "SWIMMING", label: "Swimming" },
  { value: "WEIGHT_TRAINING", label: "Weight Training" },
  { value: "YOGA", label: "Yoga" },
  { value: "HIIT", label: "HIIT" },
  { value: "CARDIO", label: "Cardio" },
  { value: "STRETCHING", label: "Stretching" },
  { value: "LEG_TRAINING", label: "Leg Training" },
  { value: "CHEST_TRAINING", label: "Chest Training" },
  { value: "BACK_TRAINING", label: "Back Training" },
  { value: "OTHER", label: "Other" }
];

const ActivityForm = ({onActivityAdded}) => {

  const [activity, setActivity] =useState({
    type: "RUNNING", duration:'', caloriesBurned:'',
    additionalMetrics:{}
  });

    const handleSubmit= async(e)=>{
      e.preventDefault();
      try{
        await addActivity(activity);
        onActivityAdded();
        setActivity({
          type: "RUNNING", duration:'', caloriesBurned:'',
          additionalMetrics:{}
        })
      }catch(error){
         console.error(error);
      }
    }

  return (
    <Paper elevation={2} sx={{ p: 3, mb: 4, borderRadius: 2 }}>
      <Typography variant="h5" gutterBottom sx={{ fontWeight: 600, color: 'primary.main' }}>
        Add New Activity
      </Typography>
      <Box component="form" onSubmit={handleSubmit}>
       <FormControl fullWidth sx={{mb: 2}}>
        <InputLabel>Activity Type</InputLabel>
          <Select
            value={activity.type}
            onChange={(e)=> {setActivity({...activity, type: e.target.value})}}
          >
            {ACTIVITY_TYPES.map((type) => (
              <MenuItem key={type.value} value={type.value}>{type.label}</MenuItem>
            ))}
         </Select>
       </FormControl>

       <TextField fullWidth
        label="Duration (minutes)"
        type='number'
        sx={{ mb: 2}}
        value={activity.duration}
        onChange={(e) => {setActivity({...activity, duration: e.target.value})}}
       />

       <TextField fullWidth
        label="Calories Burned"
        type='number'
        sx={{ mb: 2}}
        value={activity.caloriesBurned}
        onChange={(e) => {setActivity({...activity, caloriesBurned: e.target.value})}}
       />

       <Button type='submit' variant='contained' size="large" fullWidth sx={{ py: 1.2, fontWeight: 600 }}>
        Add Activity
       </Button>
      </Box>
    </Paper>
  );
};

export default ActivityForm;