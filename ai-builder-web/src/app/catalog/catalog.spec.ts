import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Catalog } from './catalog';
import { ComponentManifest } from './manifest';

const endpoint = '/api/v1/components';
const skill: ComponentManifest = {
  id: 'alpha',
  name: 'Alpha skill',
  version: 'preview',
  type: 'SKILL',
  description: 'First component',
};
const harness: ComponentManifest = {
  id: 'zulu',
  name: 'Zulu harness',
  version: '1.0',
  type: 'HARNESS',
  description: 'Last component',
};

describe('Component catalog page', () => {
  let fixture: ComponentFixture<Catalog>;
  let http: HttpTestingController;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Catalog],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Catalog);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    http.verify();
  });

  function getList() {
    return http.expectOne({ method: 'GET', url: endpoint });
  }

  function fillForm(manifest: ComponentManifest) {
    for (const [field, value] of Object.entries(manifest)) {
      const control = page.querySelector<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>(
        `#component-${field}`,
      )!;
      control.value = value;
      control.dispatchEvent(new Event(field === 'type' ? 'change' : 'input', { bubbles: true }));
    }
  }

  function submitForm() {
    page.querySelector('form')!.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();
  }

  it('shows loading and then the empty state', () => {
    expect(page.querySelector('[aria-busy="true"]')).not.toBeNull();
    expect(page.querySelector('[role="status"]')!.textContent).toContain('Loading components');
    expect(page.querySelector<HTMLButtonElement>('[type="submit"]')!.disabled).toBe(true);

    getList().flush([]);
    fixture.detectChanges();

    expect(page.textContent).toContain('No components yet');
    expect(page.querySelector('[aria-busy="false"]')).not.toBeNull();
  });

  it('retries a failed list request and renders the returned manifest', () => {
    getList().flush(null, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();
    expect(page.querySelector('[role="alert"]')!.textContent).toContain('Could not load');

    page.querySelector<HTMLButtonElement>('button[type="button"]')!.click();
    getList().flush([harness]);
    fixture.detectChanges();

    const item = page.querySelector('article')!;
    expect(item.querySelector('h3')!.textContent).toBe(harness.name);
    expect(item.textContent).toContain('Harness');
    expect(item.textContent).toContain(harness.version);
    expect(item.textContent).toContain(harness.description);
    expect(page.querySelector('[role="alert"]')).toBeNull();
  });

  it('posts the form and inserts the returned manifest in ID order', () => {
    getList().flush([harness]);
    fixture.detectChanges();
    fillForm(skill);
    submitForm();

    const create = http.expectOne({ method: 'POST', url: endpoint });
    expect(create.request.body).toEqual(skill);
    expect(page.querySelector<HTMLButtonElement>('[type="submit"]')!.disabled).toBe(true);
    create.flush(skill, { status: 201, statusText: 'Created' });
    fixture.detectChanges();

    expect(Array.from(page.querySelectorAll('article h3'), (heading) => heading.textContent))
      .toEqual([skill.name, harness.name]);
    expect(page.querySelector('[role="status"]')!.textContent).toContain('Alpha skill was added');
    expect(page.querySelector<HTMLInputElement>('#component-id')!.value).toBe('');
  });

  it('shows client and server errors and preserves rejected input', () => {
    getList().flush([]);
    fixture.detectChanges();
    submitForm();

    http.expectNone({ method: 'POST', url: endpoint });
    expect(page.querySelector('#id-error')!.textContent).toContain('This field is required');
    expect(page.querySelector('[role="alert"]')!.textContent).toContain('Check the highlighted fields');

    fillForm({ ...skill, name: '\u00A0' });
    submitForm();
    http.expectNone({ method: 'POST', url: endpoint });
    expect(page.querySelector('#name-error')!.textContent).toContain('This field is required');

    fillForm(skill);
    submitForm();
    http.expectOne({ method: 'POST', url: endpoint }).flush(
      { code: 'VALIDATION_FAILED', message: 'Component fields are invalid.', fieldErrors: { name: 'Check the name.' } },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')!.textContent).toContain('Component fields are invalid');
    expect(page.querySelector('#name-error')!.textContent).toContain('Check the name');
    expect(page.querySelector<HTMLInputElement>('#component-name')!.value).toBe(skill.name);
    expect(page.querySelector('article')).toBeNull();
  });

  it('reports a duplicate without replacing the displayed component', () => {
    getList().flush([skill]);
    fixture.detectChanges();
    fillForm({ ...skill, name: 'Replacement' });
    submitForm();
    http.expectOne({ method: 'POST', url: endpoint }).flush(
      { code: 'COMPONENT_ALREADY_EXISTS', message: 'Component already exists.', fieldErrors: {} },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')!.textContent).toContain('Component already exists');
    expect(page.querySelector('article h3')!.textContent).toBe(skill.name);
    expect(page.querySelector<HTMLInputElement>('#component-name')!.value).toBe('Replacement');
  });
});
