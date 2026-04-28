import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { ButtonModule } from 'primeng/button';
import { FileUploadModule } from 'primeng/fileupload';
import { InputNumberModule } from 'primeng/inputnumber';
import { Book } from '../../models/book.model';

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [CommonModule, FormsModule, DialogModule, InputTextModule, TextareaModule, ButtonModule, FileUploadModule, InputNumberModule],
  template: `
    <p-dialog
      [header]="editBook ? 'Uredi knjigu' : 'Nova knjiga'"
      [(visible)]="visible"
      [modal]="true"
      [style]="{ width: '500px' }"
      (onHide)="onCancel()">

      <div class="form-grid">
        <div class="field">
          <label for="title">Naslov *</label>
          <input pInputText id="title" [(ngModel)]="title" class="w-full" />
        </div>

        <div class="field">
          <label for="author">Autor *</label>
          <input pInputText id="author" [(ngModel)]="author" class="w-full" />
        </div>

        <div class="field">
          <label for="description">Opis</label>
          <textarea pTextarea id="description" [(ngModel)]="description" rows="3" class="w-full"></textarea>
        </div>

        <div class="field">
          <label for="isbn">ISBN</label>
          <input pInputText id="isbn" [(ngModel)]="isbn" class="w-full" />
        </div>

        <div class="field">
          <label for="year">Godina izdanja</label>
          <p-inputnumber id="year" [(ngModel)]="publishedYear" [useGrouping]="false" class="w-full" />
        </div>

        <div class="field">
          <label>PDF datoteka</label>
          <p-fileupload
            mode="basic"
            accept="application/pdf"
            [maxFileSize]="52428800"
            chooseLabel="Odaberi PDF"
            (onSelect)="onFileSelect($event)"
            [auto]="false" />
          @if (editBook?.hasPdf && !selectedFile) {
            <small class="current-pdf"><i class="pi pi-file-pdf"></i> {{ editBook!.pdfFileName }}</small>
          }
        </div>
      </div>

      <ng-template #footer>
        <p-button label="Odustani" severity="secondary" (onClick)="onCancel()" />
        <p-button [label]="editBook ? 'Spremi' : 'Dodaj'" (onClick)="onSave()" [disabled]="!title || !author" />
      </ng-template>
    </p-dialog>
  `,
  styles: [`
    .form-grid { display: flex; flex-direction: column; gap: 1rem; }
    .field { display: flex; flex-direction: column; gap: 0.25rem; }
    .field label { font-weight: 600; font-size: 0.875rem; }
    .w-full { width: 100%; }
    .current-pdf { color: #666; margin-top: 0.25rem; i { margin-right: 0.25rem; color: #e74c3c; } }
  `]
})
export class BookFormComponent implements OnChanges {
  @Input() visible = false;
  @Input() editBook: Book | null = null;
  @Output() visibleChange = new EventEmitter<boolean>();
  @Output() save = new EventEmitter<FormData>();

  title = '';
  author = '';
  description = '';
  isbn = '';
  publishedYear: number | null = null;
  selectedFile: File | null = null;

  ngOnChanges(): void {
    if (this.editBook) {
      this.title = this.editBook.title;
      this.author = this.editBook.author;
      this.description = this.editBook.description ?? '';
      this.isbn = this.editBook.isbn ?? '';
      this.publishedYear = this.editBook.publishedYear;
    } else {
      this.resetForm();
    }
    this.selectedFile = null;
  }

  onFileSelect(event: { files: File[] }): void {
    this.selectedFile = event.files[0] ?? null;
  }

  onSave(): void {
    const formData = new FormData();
    formData.append('title', this.title);
    formData.append('author', this.author);
    if (this.description) formData.append('description', this.description);
    if (this.isbn) formData.append('isbn', this.isbn);
    if (this.publishedYear) formData.append('publishedYear', this.publishedYear.toString());
    if (this.selectedFile) formData.append('pdf', this.selectedFile);
    this.save.emit(formData);
    this.onCancel();
  }

  onCancel(): void {
    this.visible = false;
    this.visibleChange.emit(false);
    this.resetForm();
  }

  private resetForm(): void {
    this.title = '';
    this.author = '';
    this.description = '';
    this.isbn = '';
    this.publishedYear = null;
    this.selectedFile = null;
  }
}
