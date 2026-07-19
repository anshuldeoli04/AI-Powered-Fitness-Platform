import React, { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  Paper,
  Typography,
  Chip,
  Box,
  Button,
  CircularProgress
} from "@mui/material";
import { getActivity, getRecommendation } from "../services/api";

const ActivityDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();

  const [activity, setActivity] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let interval;

    const fetchActivity = async () => {
      try {
        const activityResponse = await getActivity(id);
        const act = activityResponse.data;

        setActivity(act);
        setLoading(false);

        // Recommendation polling every 3 sec
        interval = setInterval(async () => {
          try {
            const response = await getRecommendation(id);

            if (response.status === 200 && response.data) {
              setActivity((prev) => ({
                ...prev,
                recommendation: response.data
              }));

              clearInterval(interval);
            }
          } catch (err) {
            // Recommendation abhi generate nahi hui
            console.log("Waiting for AI recommendation...");
          }
        }, 3000);

      } catch (error) {
        console.error(error);
        setLoading(false);
      }
    };

    if (id) {
      fetchActivity();
    }

    return () => {
      if (interval) clearInterval(interval);
    };
  }, [id]);

  if (loading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", mt: 4 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!activity) {
    return <Typography>No Activity Found</Typography>;
  }

  return (
    <Paper elevation={2} sx={{ p: 3, mt: 2 }}>
      <Button onClick={() => navigate("/activities")}>
        ← BACK
      </Button>

      <Typography variant="h5" sx={{ mt: 2 }}>
        Activity Details
      </Typography>

      <Box sx={{ display: "flex", gap: 2, mt: 2, flexWrap: "wrap" }}>
        <Chip label={activity.type} />
        <Chip label={`Duration : ${activity.duration} min`} />
        <Chip label={`Calories : ${activity.caloriesBurned}`} />
      </Box>

      <Box
        sx={{
          mt: 4,
          p: 2,
          borderRadius: 2,
          bgcolor: "#f5f5f5"
        }}
      >
        <Typography variant="h6">
          🤖 AI Recommendation
        </Typography>

        {activity.recommendation ? (
          <Typography sx={{ mt: 1 }}>
            {typeof activity.recommendation === "string"
              ? activity.recommendation
              : JSON.stringify(activity.recommendation, null, 2)}
          </Typography>
        ) : (
          <Typography sx={{ mt: 1, color: "gray" }}>
            ⏳ AI Recommendation is being generated...
          </Typography>
        )}
      </Box>
    </Paper>
  );
};

export default ActivityDetails;