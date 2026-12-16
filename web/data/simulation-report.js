window.AIRPORT_SIMULATION_REPORT = {
  "config": {
    "runwayName": "Pista 09L",
    "gateCount": 3,
    "gateNames": ["G1", "G2", "G3"],
    "maxTicks": 1000
  },
  "summary": {
    "totalMinutes": 16,
    "totalFlights": 6,
    "completedFlights": 6,
    "runwayCollisions": 0
  },
  "flights": [
    {
      "flightId": "LA3001",
      "arrivalMinute": 1,
      "deboardingMinutes": 2,
      "boardingMinutes": 2
    },
    {
      "flightId": "G31002",
      "arrivalMinute": 1,
      "deboardingMinutes": 2,
      "boardingMinutes": 3
    },
    {
      "flightId": "AD4003",
      "arrivalMinute": 2,
      "deboardingMinutes": 2,
      "boardingMinutes": 2
    },
    {
      "flightId": "LA3004",
      "arrivalMinute": 4,
      "deboardingMinutes": 1,
      "boardingMinutes": 2
    },
    {
      "flightId": "G31005",
      "arrivalMinute": 5,
      "deboardingMinutes": 2,
      "boardingMinutes": 1
    },
    {
      "flightId": "AD4006",
      "arrivalMinute": 9,
      "deboardingMinutes": 1,
      "boardingMinutes": 2
    }
  ],
  "ticks": [
    {
      "minute": 1,
      "runwayOccupants": ["LA3001"],
      "gateAssignments": {"G1": "LA3001"},
      "waitingToLand": ["G31002"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "LANDING", "assignedGate": "G1", "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 2,
      "runwayOccupants": ["G31002"],
      "gateAssignments": {"G1": "LA3001", "G2": "G31002"},
      "waitingToLand": ["AD4003"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "DEBOARDING", "assignedGate": "G1", "remainingStageMinutes": 2},
        {"flightId": "G31002", "status": "LANDING", "assignedGate": "G2", "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 3,
      "runwayOccupants": ["AD4003"],
      "gateAssignments": {"G1": "LA3001", "G2": "G31002", "G3": "AD4003"},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "DEBOARDING", "assignedGate": "G1", "remainingStageMinutes": 1},
        {"flightId": "G31002", "status": "DEBOARDING", "assignedGate": "G2", "remainingStageMinutes": 2},
        {"flightId": "AD4003", "status": "LANDING", "assignedGate": "G3", "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 4,
      "runwayOccupants": [],
      "gateAssignments": {"G1": "LA3001", "G2": "G31002", "G3": "AD4003"},
      "waitingToLand": ["LA3004"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "BOARDING", "assignedGate": "G1", "remainingStageMinutes": 2},
        {"flightId": "G31002", "status": "DEBOARDING", "assignedGate": "G2", "remainingStageMinutes": 1},
        {"flightId": "AD4003", "status": "DEBOARDING", "assignedGate": "G3", "remainingStageMinutes": 2},
        {"flightId": "LA3004", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 5,
      "runwayOccupants": [],
      "gateAssignments": {"G1": "LA3001", "G2": "G31002", "G3": "AD4003"},
      "waitingToLand": ["LA3004", "G31005"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "BOARDING", "assignedGate": "G1", "remainingStageMinutes": 1},
        {"flightId": "G31002", "status": "BOARDING", "assignedGate": "G2", "remainingStageMinutes": 3},
        {"flightId": "AD4003", "status": "DEBOARDING", "assignedGate": "G3", "remainingStageMinutes": 1},
        {"flightId": "LA3004", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 6,
      "runwayOccupants": ["LA3001"],
      "gateAssignments": {"G2": "G31002", "G3": "AD4003"},
      "waitingToLand": ["LA3004", "G31005"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "BOARDING", "assignedGate": "G2", "remainingStageMinutes": 2},
        {"flightId": "AD4003", "status": "BOARDING", "assignedGate": "G3", "remainingStageMinutes": 2},
        {"flightId": "LA3004", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 7,
      "runwayOccupants": ["LA3004"],
      "gateAssignments": {"G1": "LA3004", "G2": "G31002", "G3": "AD4003"},
      "waitingToLand": ["G31005"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "BOARDING", "assignedGate": "G2", "remainingStageMinutes": 1},
        {"flightId": "AD4003", "status": "BOARDING", "assignedGate": "G3", "remainingStageMinutes": 1},
        {"flightId": "LA3004", "status": "LANDING", "assignedGate": "G1", "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 8,
      "runwayOccupants": ["G31002"],
      "gateAssignments": {"G1": "LA3004", "G3": "AD4003"},
      "waitingToLand": ["G31005"],
      "waitingToTakeoff": ["AD4003"],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "WAITING_TO_TAKEOFF", "assignedGate": "G3", "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "DEBOARDING", "assignedGate": "G1", "remainingStageMinutes": 1},
        {"flightId": "G31005", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "SCHEDULED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 9,
      "runwayOccupants": ["G31005"],
      "gateAssignments": {"G1": "LA3004", "G2": "G31005", "G3": "AD4003"},
      "waitingToLand": ["AD4006"],
      "waitingToTakeoff": ["AD4003"],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "WAITING_TO_TAKEOFF", "assignedGate": "G3", "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "BOARDING", "assignedGate": "G1", "remainingStageMinutes": 2},
        {"flightId": "G31005", "status": "LANDING", "assignedGate": "G2", "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 10,
      "runwayOccupants": ["AD4003"],
      "gateAssignments": {"G1": "LA3004", "G2": "G31005"},
      "waitingToLand": ["AD4006"],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "BOARDING", "assignedGate": "G1", "remainingStageMinutes": 1},
        {"flightId": "G31005", "status": "DEBOARDING", "assignedGate": "G2", "remainingStageMinutes": 2},
        {"flightId": "AD4006", "status": "WAITING_TO_LAND", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 11,
      "runwayOccupants": ["AD4006"],
      "gateAssignments": {"G1": "LA3004", "G2": "G31005", "G3": "AD4006"},
      "waitingToLand": [],
      "waitingToTakeoff": ["LA3004"],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "WAITING_TO_TAKEOFF", "assignedGate": "G1", "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "DEBOARDING", "assignedGate": "G2", "remainingStageMinutes": 1},
        {"flightId": "AD4006", "status": "LANDING", "assignedGate": "G3", "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 12,
      "runwayOccupants": ["LA3004"],
      "gateAssignments": {"G2": "G31005", "G3": "AD4006"},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "BOARDING", "assignedGate": "G2", "remainingStageMinutes": 1},
        {"flightId": "AD4006", "status": "DEBOARDING", "assignedGate": "G3", "remainingStageMinutes": 1}
      ]
    },
    {
      "minute": 13,
      "runwayOccupants": ["G31005"],
      "gateAssignments": {"G3": "AD4006"},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "BOARDING", "assignedGate": "G3", "remainingStageMinutes": 2}
      ]
    },
    {
      "minute": 14,
      "runwayOccupants": [],
      "gateAssignments": {"G3": "AD4006"},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "BOARDING", "assignedGate": "G3", "remainingStageMinutes": 1}
      ]
    },
    {
      "minute": 15,
      "runwayOccupants": ["AD4006"],
      "gateAssignments": {},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "TAKING_OFF", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    },
    {
      "minute": 16,
      "runwayOccupants": [],
      "gateAssignments": {},
      "waitingToLand": [],
      "waitingToTakeoff": [],
      "flights": [
        {"flightId": "LA3001", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31002", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4003", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "LA3004", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "G31005", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0},
        {"flightId": "AD4006", "status": "COMPLETED", "assignedGate": null, "remainingStageMinutes": 0}
      ]
    }
  ],
  "events": [
    {"minute": 1, "type": "ARRIVED_IN_ORBIT", "flightId": "LA3001", "gateName": null, "runwayName": null},
    {"minute": 1, "type": "ARRIVED_IN_ORBIT", "flightId": "G31002", "gateName": null, "runwayName": null},
    {"minute": 1, "type": "LANDING_STARTED", "flightId": "LA3001", "gateName": "G1", "runwayName": "Pista 09L"},
    {"minute": 2, "type": "DEBOARDING_STARTED", "flightId": "LA3001", "gateName": "G1", "runwayName": null},
    {"minute": 2, "type": "ARRIVED_IN_ORBIT", "flightId": "AD4003", "gateName": null, "runwayName": null},
    {"minute": 2, "type": "LANDING_STARTED", "flightId": "G31002", "gateName": "G2", "runwayName": "Pista 09L"},
    {"minute": 3, "type": "DEBOARDING_STARTED", "flightId": "G31002", "gateName": "G2", "runwayName": null},
    {"minute": 3, "type": "LANDING_STARTED", "flightId": "AD4003", "gateName": "G3", "runwayName": "Pista 09L"},
    {"minute": 4, "type": "BOARDING_STARTED", "flightId": "LA3001", "gateName": "G1", "runwayName": null},
    {"minute": 4, "type": "DEBOARDING_STARTED", "flightId": "AD4003", "gateName": "G3", "runwayName": null},
    {"minute": 4, "type": "ARRIVED_IN_ORBIT", "flightId": "LA3004", "gateName": null, "runwayName": null},
    {"minute": 5, "type": "BOARDING_STARTED", "flightId": "G31002", "gateName": "G2", "runwayName": null},
    {"minute": 5, "type": "ARRIVED_IN_ORBIT", "flightId": "G31005", "gateName": null, "runwayName": null},
    {"minute": 6, "type": "READY_FOR_TAKEOFF", "flightId": "LA3001", "gateName": "G1", "runwayName": null},
    {"minute": 6, "type": "BOARDING_STARTED", "flightId": "AD4003", "gateName": "G3", "runwayName": null},
    {"minute": 6, "type": "TAKEOFF_STARTED", "flightId": "LA3001", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 7, "type": "FLIGHT_COMPLETED", "flightId": "LA3001", "gateName": null, "runwayName": null},
    {"minute": 7, "type": "LANDING_STARTED", "flightId": "LA3004", "gateName": "G1", "runwayName": "Pista 09L"},
    {"minute": 8, "type": "READY_FOR_TAKEOFF", "flightId": "G31002", "gateName": "G2", "runwayName": null},
    {"minute": 8, "type": "READY_FOR_TAKEOFF", "flightId": "AD4003", "gateName": "G3", "runwayName": null},
    {"minute": 8, "type": "DEBOARDING_STARTED", "flightId": "LA3004", "gateName": "G1", "runwayName": null},
    {"minute": 8, "type": "TAKEOFF_STARTED", "flightId": "G31002", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 9, "type": "BOARDING_STARTED", "flightId": "LA3004", "gateName": "G1", "runwayName": null},
    {"minute": 9, "type": "FLIGHT_COMPLETED", "flightId": "G31002", "gateName": null, "runwayName": null},
    {"minute": 9, "type": "ARRIVED_IN_ORBIT", "flightId": "AD4006", "gateName": null, "runwayName": null},
    {"minute": 9, "type": "LANDING_STARTED", "flightId": "G31005", "gateName": "G2", "runwayName": "Pista 09L"},
    {"minute": 10, "type": "DEBOARDING_STARTED", "flightId": "G31005", "gateName": "G2", "runwayName": null},
    {"minute": 10, "type": "TAKEOFF_STARTED", "flightId": "AD4003", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 11, "type": "READY_FOR_TAKEOFF", "flightId": "LA3004", "gateName": "G1", "runwayName": null},
    {"minute": 11, "type": "FLIGHT_COMPLETED", "flightId": "AD4003", "gateName": null, "runwayName": null},
    {"minute": 11, "type": "LANDING_STARTED", "flightId": "AD4006", "gateName": "G3", "runwayName": "Pista 09L"},
    {"minute": 12, "type": "BOARDING_STARTED", "flightId": "G31005", "gateName": "G2", "runwayName": null},
    {"minute": 12, "type": "DEBOARDING_STARTED", "flightId": "AD4006", "gateName": "G3", "runwayName": null},
    {"minute": 12, "type": "TAKEOFF_STARTED", "flightId": "LA3004", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 13, "type": "READY_FOR_TAKEOFF", "flightId": "G31005", "gateName": "G2", "runwayName": null},
    {"minute": 13, "type": "BOARDING_STARTED", "flightId": "AD4006", "gateName": "G3", "runwayName": null},
    {"minute": 13, "type": "FLIGHT_COMPLETED", "flightId": "LA3004", "gateName": null, "runwayName": null},
    {"minute": 13, "type": "TAKEOFF_STARTED", "flightId": "G31005", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 14, "type": "FLIGHT_COMPLETED", "flightId": "G31005", "gateName": null, "runwayName": null},
    {"minute": 15, "type": "READY_FOR_TAKEOFF", "flightId": "AD4006", "gateName": "G3", "runwayName": null},
    {"minute": 15, "type": "TAKEOFF_STARTED", "flightId": "AD4006", "gateName": null, "runwayName": "Pista 09L"},
    {"minute": 16, "type": "FLIGHT_COMPLETED", "flightId": "AD4006", "gateName": null, "runwayName": null}
  ]
};
