import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { TagModule } from 'primeng/tag';
import { ConfirmationService, MessageService } from 'primeng/api';
import { BookService } from '../../services/book.service';
import { BookFormComponent } from '../book-form/book-form.component';
import { Book } from '../../models/book.model';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [CommonModule, TableModule, ButtonModule, ToastModule, ConfirmDialogModule, TagModule, BookFormComponent],
  providers: [MessageService, ConfirmationService],
  template: `
    <p-toast />
    <p-confirmdialog />

    <div class="toolbar">
      <h2>Knjige ({{ books.length }})</h2>
      <p-button label="Nova knjiga" icon="pi pi-plus" (onClick)="openNew()" />
    </div>

    <p-table [value]="books" [paginator]="true" [rows]="10" [rowsPerPageOptions]="[5, 10, 25]"
             [loading]="loading" stripedRows>
      <ng-template #header>
        <tr>
          <th>Naslov</th>
          <th>Autor</th>
          <th>Godina</th>
          <th>ISBN</th>
          <th>PDF</th>
          <th style="width: 12rem">Akcije</th>
        </tr>
      </ng-template>
      <ng-template #body let-book>
        <tr>
          <td>{{ book.title }}</td>
          <td>{{ book.author }}</td>
          <td>{{ book.publishedYear ?? '-' }}</td>
          <td>{{ book.isbn ?? '-' }}</td>
          <td>
            @if (book.hasPdf) {
              <p-tag value="PDF" severity="success" icon="pi pi-file-pdf" />
            } @else {
              <p-tag value="Nema" severity="secondary" />
            }
          </td>
          <td>
            <div class="action-buttons">
              @if (book.hasPdf) {
                <p-button icon="pi pi-download" severity="info" [text]="true" [rounded]="true"
                          pTooltip="Preuzmi PDF" (onClick)="downloadPdf(book)" />
              }
              <p-button icon="pi pi-pencil" severity="success" [text]="true" [rounded]="true"
                        pTooltip="Uredi" (onClick)="editBook(book)" />
              <p-button icon="pi pi-trash" severity="danger" [text]="true" [rounded]="true"
                        pTooltip="Obriši" (onClick)="confirmDelete(book)" />
            </div>
          </td>
        </tr>
      </ng-template>
      <ng-template #emptymessage>
        <tr>
          <td colspan="6" style="text-align: center; padding: 2rem; color: #999;">
            <i class="pi pi-inbox" style="font-size: 2rem; display: block; margin-bottom: 0.5rem;"></i>
            Nema knjiga. Kliknite "Nova knjiga" za dodavanje.
          </td>
        </tr>
      </ng-template>
    </p-table>

    <app-book-form
      [(visible)]="showForm"
      [editBook]="selectedBook"
      (save)="onSave($event)" />
  `,
  styles: [`
    .toolbar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1rem;
      h2 { margin: 0; color: #333; }
    }
    .action-buttons { display: flex; gap: 0.25rem; }
  `]
})
export class BookListComponent implements OnInit {
  books: Book[] = [];
  loading = false;
  showForm = false;
  selectedBook: Book | null = null;

  constructor(
    private bookService: BookService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading = true;
    this.bookService.getAll().subscribe({
      next: (books) => {
        this.books = books;
        this.loading = false;
      },
      error: () => {
        this.messageService.add({ severity: 'error', summary: 'Greška', detail: 'Nije moguće učitati knjige' });
        this.loading = false;
      }
    });
  }

  openNew(): void {
    this.selectedBook = null;
    this.showForm = true;
  }

  editBook(book: Book): void {
    this.selectedBook = book;
    this.showForm = true;
  }

  onSave(formData: FormData): void {
    const action = this.selectedBook
      ? this.bookService.update(this.selectedBook.id, formData)
      : this.bookService.create(formData);

    action.subscribe({
      next: () => {
        this.messageService.add({
          severity: 'success',
          summary: 'Uspjeh',
          detail: this.selectedBook ? 'Knjiga ažurirana' : 'Knjiga dodana'
        });
        this.loadBooks();
      },
      error: () => {
        this.messageService.add({ severity: 'error', summary: 'Greška', detail: 'Operacija nije uspjela' });
      }
    });
  }

  downloadPdf(book: Book): void {
    this.bookService.downloadPdf(book.id);
  }

  confirmDelete(book: Book): void {
    this.confirmationService.confirm({
      message: `Jeste li sigurni da želite obrisati "${book.title}"?`,
      header: 'Potvrda brisanja',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Da, obriši',
      rejectLabel: 'Odustani',
      accept: () => {
        this.bookService.delete(book.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Uspjeh', detail: 'Knjiga obrisana' });
            this.loadBooks();
          },
          error: () => {
            this.messageService.add({ severity: 'error', summary: 'Greška', detail: 'Brisanje nije uspjelo' });
          }
        });
      }
    });
  }
}
