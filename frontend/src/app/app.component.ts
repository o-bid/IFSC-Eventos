import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ContentItem, ContentService, ContentType } from './content.service';

@Component({
 selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],
 template:`
 <div class="shell">
  <aside class="sidebar">
   <div class="brand"><div class="brand-icon">IF</div><div><b>IFSC Eventos</b><small>PAINEL DE GESTÃO</small></div></div>
   <div class="side-label">MENU PRINCIPAL</div>
   <button class="nav active" (click)="filter='ALL'">▦ <span>Visão geral</span></button>
   <button class="nav" (click)="loadDashboard()">▥ <span>Indicadores reais</span></button>
   <button class="nav" (click)="filter='NEWS'">◈ <span>Notícias</span></button>
   <button class="nav" (click)="filter='COURSE'">▤ <span>Cursos</span></button>
   <button class="nav" (click)="filter='EVENT'">◷ <span>Eventos</span></button>
   <button class="nav" (click)="filter='LECTURE'">◉ <span>Palestras</span></button>
   <div class="side-bottom"><div class="avatar">AD</div><div><b>Administrador</b><small>Servidor • IFSC</small></div><span class="online"></span></div>
  </aside>
  <main class="main">
   <header><div><div class="crumb">IFSC / <span>Gestão de conteúdo</span></div><h1>Gestão de conteúdo</h1><p class="muted">Gerencie publicações, cursos e atividades acadêmicas em um só lugar.</p></div>
   <button class="primary" (click)="newItem()">＋ Novo conteúdo</button></header>
   <section class="stats">
    <article class="stat"><div class="stat-icon blue">▦</div><div><span>Total de conteúdos</span><strong>{{items.length}}</strong><small>Itens cadastrados</small></div></article>
    <article class="stat"><div class="stat-icon green">▤</div><div><span>Cursos</span><strong>{{count('COURSE')}}</strong><small>Formação acadêmica</small></div></article>
    <article class="stat"><div class="stat-icon violet">◷</div><div><span>Eventos e palestras</span><strong>{{count('EVENT')+count('LECTURE')}}</strong><small>Atividades programadas</small></div></article>
    <article class="stat"><div class="stat-icon orange">◈</div><div><span>Notícias</span><strong>{{count('NEWS')}}</strong><small>Comunicados publicados</small></div></article>
   </section>
   <section class="panel" *ngIf="dashboard as d">
    <div class="panel-head"><div><h2>Dashboard de eventos</h2><p class="muted">Indicadores calculados a partir das inscrições e presenças do backend.</p></div><button class="primary" (click)="exportCsv()">Exportar CSV / Excel</button></div>
    <section class="stats dashboard-stats">
      <article class="stat"><div class="stat-icon blue">◷</div><div><span>Eventos cadastrados</span><strong>{{d.eventsTotal}}</strong><small>{{d.publishedEvents}} publicados</small></div></article>
      <article class="stat"><div class="stat-icon green">▤</div><div><span>Inscrições</span><strong>{{d.enrollmentsTotal}}</strong><small>Registros totais</small></div></article>
      <article class="stat"><div class="stat-icon violet">✓</div><div><span>Check-ins</span><strong>{{d.checkInsTotal}}</strong><small>Presenças confirmadas</small></div></article>
      <article class="stat"><div class="stat-icon orange">♙</div><div><span>Estudantes</span><strong>{{d.studentsTotal}}</strong><small>{{d.certificatesEligible}} certificados elegíveis</small></div></article>
    </section>
   </section>
   <section class="panel">
    <div class="panel-head"><div><h2>Conteúdos cadastrados</h2><p class="muted">Visualize e gerencie os conteúdos do portal.</p></div><div class="filters"><input [(ngModel)]="search" placeholder="⌕  Buscar conteúdo..." aria-label="Buscar conteúdo"><select [(ngModel)]="filter"><option value="ALL">Todas as categorias</option><option value="NEWS">Notícias</option><option value="COURSE">Cursos</option><option value="EVENT">Eventos</option><option value="LECTURE">Palestras</option></select></div></div>
    <div class="table-wrap"><table><thead><tr><th>CONTEÚDO</th><th>CATEGORIA</th><th>DATA / LOCAL</th><th>STATUS</th><th>AÇÕES</th></tr></thead>
    <tbody><tr *ngFor="let item of filtered()"><td><div class="item-title">{{item.title}}</div><div class="item-desc">{{item.description}}</div></td><td><span class="tag" [class]="tagClass(item.type)">{{label(item.type)}}</span></td><td><div>{{item.startsAt ? (item.startsAt | date:'dd/MM/yyyy HH:mm') : '—'}}</div><small class="muted">{{item.location || 'Sem local definido'}}</small></td><td><span class="status" [class.off]="!item.published"><i></i>{{item.published?'Publicado':'Rascunho'}}</span></td><td><button class="icon-btn" title="Editar" (click)="edit(item)">✎</button><button class="icon-btn danger" title="Excluir" (click)="remove(item)">⌫</button></td></tr>
    <tr *ngIf="filtered().length===0"><td colspan="5" class="empty">Nenhum conteúdo encontrado.</td></tr></tbody></table></div>
    <div class="table-foot">Exibindo <b>{{filtered().length}}</b> de <b>{{items.length}}</b> conteúdos <button (click)="load()">↻ Atualizar</button></div>
   </section>
   <footer>© 2026 IFSC Eventos · Plataforma acadêmica <span>Desenvolvido para a comunidade IFSC</span></footer>
  </main>
 </div>
 <div class="modal-backdrop" *ngIf="showForm" (click)="showForm=false">
  <section class="modal" (click)="$event.stopPropagation()">
   <div class="modal-head"><div><h2>{{editingId?'Editar conteúdo':'Novo conteúdo'}}</h2><p class="muted">Preencha os dados da publicação.</p></div><button class="icon-btn" (click)="showForm=false">✕</button></div>
   <form #f="ngForm" (ngSubmit)="save(f)">
    <label>Título <input name="title" [(ngModel)]="form.title" required maxlength="160" placeholder="Título do conteúdo"></label>
    <label>Categoria <select name="type" [(ngModel)]="form.type" required><option value="NEWS">Notícia</option><option value="COURSE">Curso</option><option value="EVENT">Evento</option><option value="LECTURE">Palestra</option></select></label>
    <label>Descrição <textarea name="description" [(ngModel)]="form.description" required maxlength="4000" rows="4" placeholder="Descreva o conteúdo"></textarea></label>
    <div class="two"><label>Data e hora <input type="datetime-local" name="startsAt" [(ngModel)]="form.startsAt"></label><label>Local / formato <input name="location" [(ngModel)]="form.location" maxlength="160" placeholder="Online, auditório..."></label></div>
    <label *ngIf="form.type==='COURSE'">Carga horária (horas) <input type="number" name="workloadHours" [(ngModel)]="form.workloadHours" min="1" max="1000"></label>
    <label class="check"><input type="checkbox" name="published" [(ngModel)]="form.published"> Publicar imediatamente</label>
    <p class="error" *ngIf="error">{{error}}</p>
    <div class="modal-actions"><button type="button" class="secondary" (click)="showForm=false">Cancelar</button><button type="submit" class="primary" [disabled]="f.invalid || busy">{{busy?'Salvando...':'Salvar conteúdo'}}</button></div>
   </form>
  </section>
 </div>
 `
})
export class AppComponent implements OnInit {
 private service=inject(ContentService);
 items:ContentItem[]=[]; dashboard:any=null; search=''; filter='ALL'; showForm=false; busy=false; error=''; editingId:number|undefined;
 form:ContentItem=this.blank();
 ngOnInit(){this.load();}
 loadDashboard(){this.service.dashboard().subscribe({next:d=>this.dashboard=d,error:()=>this.error='Não foi possível carregar indicadores. Verifique a API e suas permissões.'});}
 exportCsv(){this.service.exportCsv().subscribe({next:blob=>{const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download='relatorio-eventos.csv';a.click();URL.revokeObjectURL(url);},error:()=>this.error='Falha ao exportar. Confira a API e suas permissões.'});}
 load(){this.service.list().subscribe({next:v=>this.items=v,error:()=>this.error='Não foi possível carregar os conteúdos.'});}
 count(t:ContentType){return this.items.filter(i=>i.type===t).length;}
 filtered(){return this.items.filter(i=>(this.filter==='ALL'||i.type===this.filter)&&(`${i.title} ${i.description}`.toLowerCase().includes(this.search.toLowerCase())));}
 label(t:ContentType){return ({NEWS:'Notícia',COURSE:'Curso',EVENT:'Evento',LECTURE:'Palestra'} as const)[t];}
 tagClass(t:ContentType){return 'tag-'+t.toLowerCase();}
 blank():ContentItem{return {title:'',description:'',type:'COURSE',location:'',startsAt:'',workloadHours:null,published:true};}
 newItem(){this.editingId=undefined;this.form=this.blank();this.error='';this.showForm=true;}
 edit(i:ContentItem){this.editingId=i.id;this.form={...i,startsAt:i.startsAt?.slice(0,16)||''};this.error='';this.showForm=true;}
 save(f:any){if(f.invalid)return;this.busy=true;this.error='';const payload={...this.form,startsAt:this.form.startsAt||undefined,workloadHours:this.form.type==='COURSE'?this.form.workloadHours||null:null};
  const request=this.editingId?this.service.update(this.editingId,payload):this.service.create(payload);
  request.subscribe({next:()=>{this.busy=false;this.showForm=false;this.load();},error:()=>{this.busy=false;this.error='Falha ao salvar. Confira se a API está ativa e tente novamente.'}});
 }
 remove(i:ContentItem){if(!i.id||!confirm(`Excluir "${i.title}"?`))return;this.service.delete(i.id).subscribe({next:()=>this.load(),error:()=>this.error='Não foi possível excluir. Verifique se há inscrições vinculadas.'});}
}
