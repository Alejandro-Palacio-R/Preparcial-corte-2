import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly mode = signal<'login' | 'register'>('login');
  readonly loading = signal(false);
  readonly error = signal('');

  readonly form = this.fb.nonNullable.group({
    fullName: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  switchMode(mode: 'login' | 'register'): void {
    this.mode.set(mode);
    this.error.set('');
    if (mode === 'register') {
      this.form.controls.fullName.addValidators(Validators.required);
    } else {
      this.form.controls.fullName.clearValidators();
    }
    this.form.controls.fullName.updateValueAndValidity();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set(this.validationMessage());
      return;
    }

    this.loading.set(true);
    this.error.set('');
    const value = this.form.getRawValue();
    const request = this.mode() === 'login'
      ? this.auth.login({ email: value.email, password: value.password })
      : this.auth.register({ fullName: value.fullName, email: value.email, password: value.password });

    request.subscribe({
      next: () => void this.router.navigateByUrl('/dashboard'),
      error: (response) => {
        this.error.set(response.error?.message ?? 'No fue posible autenticarte');
        this.loading.set(false);
      }
    });
  }

  private validationMessage(): string {
    const fullName = this.form.controls.fullName;
    const email = this.form.controls.email;
    const password = this.form.controls.password;

    if (this.mode() === 'register' && fullName.hasError('required')) {
      return 'Ingresa tu nombre completo.';
    }
    if (email.hasError('required')) {
      return 'Ingresa tu correo.';
    }
    if (email.hasError('email')) {
      return 'Ingresa un correo valido.';
    }
    if (password.hasError('required')) {
      return 'Ingresa tu clave.';
    }
    if (password.hasError('minlength')) {
      return 'La clave debe tener al menos 6 caracteres.';
    }
    return 'Revisa los datos del formulario.';
  }
}
