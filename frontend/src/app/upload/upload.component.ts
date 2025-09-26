import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-upload',
  template: `
    <h3>Upload Photo</h3>
    <input type="file" (change)="onFileSelected($event)" />
    <button (click)="upload()" [disabled]="!file">Upload</button>
    <div *ngIf="url">Uploaded: <a [href]="url" target="_blank">{{url}}</a></div>
  `
})
export class UploadComponent {
  @Input() albumId: number | undefined;
  file: File | null = null;
  url: string | null = null;

  onFileSelected(event:any){
    const f = event.target.files[0];
    if (f) this.file = f;
  }

  async upload(){
    if (!this.file || !this.albumId) return alert('Select file and albumId must be provided');
    const token = localStorage.getItem('blog_token');
    const fd = new FormData();
    fd.append('file', this.file);
    const res = await fetch('http://localhost:8080/api/albums/' + this.albumId + '/photos/upload', {
      method: 'POST',
      headers: token ? { 'Authorization': 'Bearer ' + token } : undefined,
      body: fd
    });
    const j = await res.json();
    if (j.url) this.url = j.url;
    else alert(JSON.stringify(j));
  }
}
