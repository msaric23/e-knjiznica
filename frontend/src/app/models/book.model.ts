export interface Book {
  id: number;
  title: string;
  author: string;
  description: string | null;
  isbn: string | null;
  publishedYear: number | null;
  pdfFileName: string | null;
  hasPdf: boolean;
}
