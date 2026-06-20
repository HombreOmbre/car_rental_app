const BASE = '/api/v1';

export const getCompanies = () =>
    fetch(`${BASE}/companies`)
        .then(res => res.json());

export const getBranchCars = (branchId) =>
    fetch(`${BASE}/branches/${branchId}/cars`)
        .then(res => res.json());

export const makeReservation = (payload) =>
    fetch(`${BASE}/rentals`, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload),
    }).then(res => {
        return res.json();
    });

export const getClient = (clientId) =>
    fetch(`${BASE}/clients/${clientId}`)
        .then(res => res.json());

export const getClientRentals = (clientId) =>
    fetch(`${BASE}/clients/${clientId}/rentals/`)
        .then(res => res.json());

