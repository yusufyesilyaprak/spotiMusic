import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const authGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const token = localStorage.getItem('spoti-token');

  if (token) {
    return true; // Token exists, allow access to the route
  }

  // No token found, redirect to login page
  router.navigate(['/auth']);
  return false;
};
