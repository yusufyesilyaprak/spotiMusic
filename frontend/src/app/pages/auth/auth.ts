import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, LoginRequest } from '../../api.service';

@Component({
  selector: 'app-auth',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './auth.html',
  styleUrl: './auth.css'
})
export class AuthComponent {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  protected statusMessage = 'Enter your details to log in to the system.';
  protected errorMessage = '';

  protected readonly registerForm = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]]
  });

  protected readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required]
  });

  protected register(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }
    this.errorMessage = '';
    this.api.register(this.registerForm.getRawValue()).subscribe({
      next: () => {
        this.statusMessage = 'Registration successful. You can now log in.';
        this.loginForm.patchValue({ email: this.registerForm.getRawValue().email });
        this.registerForm.reset();
      },
      error: (error) => this.handleError(error)
    });
  }

  protected login(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    this.errorMessage = '';

    // Explicitly casting the form value to LoginRequest to satisfy TypeScript
    const payload = this.loginForm.getRawValue() as LoginRequest;

    this.api.login(payload).subscribe({
      next: (response) => {
        localStorage.setItem('spoti-token', response.accessToken);
        localStorage.setItem('spoti-role', response.role); // Save the role
        this.router.navigate(['/dashboard']);
      },
      error: (error) => this.handleError(error)
    });
  }

  // Error handling helper methods
  protected isInvalid(control: AbstractControl | null): boolean {
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  protected getControlError(control: AbstractControl | null): string {
    if (!control || !control.errors || (!control.touched && !control.dirty)) return '';
    if (control.errors['required']) return 'This field is required.';
    if (control.errors['email']) return 'Enter a valid email address.';
    if (control.errors['minlength']) return `Enter at least ${control.errors['minlength'].requiredLength} characters.`;
    return 'Invalid value.';
  }

  private handleError(error: { error?: { message?: string } }): void {
    this.errorMessage = error.error?.message ?? 'An unexpected error occurred.';
  }
}
