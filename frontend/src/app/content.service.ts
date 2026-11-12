import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, catchError, of } from 'rxjs';

export type ContentType = 'COURSE'|'EVENT'|'LECTURE'|'NEWS';
export interface ContentItem { id?:number; title:string; description:string; type:ContentType; location?:string; startsAt?:string; endsAt?:string; workloadHours?:number|null; published:boolean; }
@Injectable({providedIn:'root'})
export class ContentService {
 private http=inject(HttpClient); private base='http://localhost:8080/api';
 private options(){const token=typeof localStorage!=='undefined'?localStorage.getItem('ifsc_jwt'):null;return token?{headers:new HttpHeaders({Authorization:`Bearer ${token}`})}:{ };}
 list():Observable<ContentItem[]>{return this.http.get<ContentItem[]>(`${this.base}/admin/content`,this.options()).pipe(catchError(()=>of(this.samples)));}
 create(item:ContentItem){return this.http.post<ContentItem>(`${this.base}/admin/content`,item,this.options());}
 update(id:number,item:ContentItem){return this.http.put<ContentItem>(`${this.base}/admin/content/${id}`,item,this.options());}
 delete(id:number){return this.http.delete<void>(`${this.base}/admin/content/${id}`,this.options());}
 dashboard(){return this.http.get<{eventsTotal:number;publishedEvents:number;enrollmentsTotal:number;checkInsTotal:number;certificatesEligible:number;studentsTotal:number}>(`${this.base}/admin/dashboard`,this.options());}
 exportCsv(){return this.http.get(`${this.base}/admin/dashboard/export.csv`,{...this.options(),responseType:'blob'});}
 private samples:ContentItem[]=[
 {id:1,title:'Introdução à Programação Kotlin',description:'Fundamentos de Kotlin, tipos, funções e orientação a objetos.',type:'COURSE',location:'Online',startsAt:'2026-11-01T14:00',workloadHours:12,published:true},
 {id:2,title:'Semana de Tecnologia IFSC',description:'Mostra de projetos, oficinas e networking acadêmico.',type:'EVENT',location:'Auditório',startsAt:'2026-11-10T09:00',published:true},
 {id:3,title:'Acessibilidade Digital na Prática',description:'Inclusão e acessibilidade em interfaces.',type:'LECTURE',location:'Sala 12',startsAt:'2026-11-04T19:00',workloadHours:2,published:true},
 {id:4,title:'Inscrições abertas para a Semana de Tecnologia',description:'Confira a programação e participe.',type:'NEWS',location:'Portal IFSC',published:true}
 ];
}
