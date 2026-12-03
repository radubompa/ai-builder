import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ComponentCatalogApi } from './component-catalog-api';
import { CatalogError, ComponentManifest, ComponentType, componentTypes } from './manifest';

function nonBlank(control: AbstractControl<string>) {
  return /^\p{White_Space}*$/u.test(control.value) ? { required: true } : null;
}

@Component({
  selector: 'app-catalog',
  imports: [ReactiveFormsModule],
  templateUrl: './catalog.html',
  styleUrl: './catalog.css',
})
export class Catalog implements OnInit {
  private readonly api = inject(ComponentCatalogApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formBuilder = inject(FormBuilder).nonNullable;

  protected readonly typeLabels: Record<ComponentType, string> = {
    SKILL: 'Skill',
    MCP_SERVER: 'MCP server',
    HARNESS: 'Harness',
  };
  protected readonly types = componentTypes;
  protected readonly manifests = signal<ComponentManifest[]>([]);
  protected readonly state = signal<'loading' | 'ready' | 'error'>('loading');
  protected readonly saving = signal(false);
  protected readonly saveError = signal('');
  protected readonly savedMessage = signal('');
  protected readonly fieldErrors = signal<CatalogError['fieldErrors']>({});
  protected readonly form = this.formBuilder.group({
    id: ['', [nonBlank, Validators.maxLength(64), Validators.pattern(/^[a-z0-9]+(?:-[a-z0-9]+)*$/)]],
    name: ['', [nonBlank, Validators.maxLength(120)]],
    version: ['', [nonBlank, Validators.maxLength(64)]],
    type: this.formBuilder.control<ComponentType>('SKILL', Validators.required),
    description: ['', [nonBlank, Validators.maxLength(1000)]],
  });

  ngOnInit() {
    this.load();
  }

  protected load() {
    this.state.set('loading');
    this.api.list().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (manifests) => {
        this.manifests.set(manifests);
        this.state.set('ready');
      },
      error: () => this.state.set('error'),
    });
  }

  protected fieldMessage(field: keyof ComponentManifest): string {
    const serverError = this.fieldErrors()[field];
    if (serverError) {
      return serverError;
    }

    const control = this.form.controls[field];
    if (!control.touched) {
      return '';
    }
    if (control.hasError('required')) {
      return 'This field is required.';
    }
    if (control.hasError('pattern')) {
      return 'Use lowercase letters, digits and single internal hyphens.';
    }
    const length = control.getError('maxlength')?.requiredLength;
    return length ? `Use at most ${length} characters.` : '';
  }

  protected clearFieldError(field: keyof ComponentManifest) {
    this.fieldErrors.update((errors) => ({ ...errors, [field]: undefined }));
  }

  protected create() {
    if (this.saving() || this.state() === 'loading') {
      return;
    }
    this.savedMessage.set('');
    this.saveError.set('');
    this.fieldErrors.set({});
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.saveError.set('Check the highlighted fields.');
      return;
    }

    this.saving.set(true);
    this.api.create(this.form.getRawValue()).pipe(
      takeUntilDestroyed(this.destroyRef),
      finalize(() => this.saving.set(false)),
    ).subscribe({
      next: (manifest) => {
        this.form.reset();
        this.savedMessage.set(`${manifest.name} was added to the catalog.`);
        if (this.state() === 'error') {
          this.load();
          return;
        }
        this.manifests.update((items) =>
          [...items.filter((item) => item.id !== manifest.id), manifest].sort((a, b) =>
            a.id < b.id ? -1 : Number(a.id > b.id),
          ),
        );
      },
      error: (response: HttpErrorResponse) => {
        const error: CatalogError | undefined = response.error;
        this.saveError.set(
          typeof error?.message === 'string' ? error.message : 'Could not create the component. Try again.',
        );
        this.fieldErrors.set(error?.fieldErrors ?? {});
      },
    });
  }
}
