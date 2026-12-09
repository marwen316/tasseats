import {Component, signal, computed} from '@angular/core';
import {bootstrapApplication} from '@angular/platform-browser';
import {HttpClient, provideHttpClient} from '@angular/common/http';
interface Product {id:number;nameFr:string;nameEn:string;priceCents:number;stock:number;descriptionFr:string;descriptionEn:string;imageUrl:string;videoUrl:string}
interface Line {id:number;qty:number}
@Component({selector:'app-root',template:`
<div class="announcement">{{en()?'Mediterranean pantry • Demo store':'Épicerie méditerranéenne • Boutique de démonstration'}}</div>
<header><a class="brand" href="#home">TASSEATS<small>ÉPICERIE MÉDITERRANÉENNE</small></a><nav><a href="#catalog">{{en()?'Shop':'Boutique'}}</a><button class="plain" (click)="en.set(!en())">{{en()?'FR':'EN'}}</button><button (click)="open.set(true)">{{en()?'Cart':'Panier'}} · {{count()}}</button></nav></header>
<main id="home"><section class="hero"><div><small>LE GOÛT DU SOLEIL</small><h1>{{en()?'The Mediterranean at your table.':'La Méditerranée à votre table.'}}</h1><p>{{en()?'Discover bold flavours and pantry essentials.':'Découvrez des saveurs généreuses et des produits de caractère.'}}</p><a class="cta" href="#catalog">{{en()?'Explore the shop':'Découvrir la boutique'}} →</a></div><div class="art" aria-hidden="true">✳<span>TASSEATS</span><small>HARISSA</small></div></section>
<section id="catalog"><div class="sectionhead"><div><small>LA SÉLECTION</small><h2>{{en()?'Our products':'Nos produits'}}</h2></div><span>{{products().length}} {{en()?'products':'produits'}}</span></div>
@if(error()){<p role="alert">{{en()?'Catalog unavailable':'Catalogue indisponible'}}</p>}
@else if(loading()){<p>{{en()?'Loading…':'Chargement…'}}</p>}
@else if(!products().length){<p>{{en()?'Coming soon':'Bientôt disponibles'}}</p>}
<div class="products">@for(p of products();track p.id){<article><button class="productart" (click)="selected.set(p)" [attr.aria-label]="name(p)">@if(p.imageUrl){<img [src]="p.imageUrl" [alt]="name(p)">}@else{<span>✳</span><strong>TASSEATS</strong><small>{{name(p)}}</small>}</button><div class="productbody"><small>{{en()?'Pantry':'Épicerie'}}</small><h3><button class="plain" (click)="selected.set(p)">{{name(p)}}</button></h3><div class="price">{{money(p.priceCents)}}</div><button (click)="add(p.id)" [disabled]="p.stock<=0">{{en()?'Add to cart':'Ajouter au panier'}}</button></div></article>}</div></section></main>
<footer><strong>TASSEATS</strong><p>{{en()?'Demo only — no real purchases.':'Démonstration — aucun achat réel.'}}</p></footer>
@if(selected();as p){<div class="overlay" (click)="selected.set(null)"></div><section class="detail" role="dialog" aria-label="Produit"><button class="plain close" (click)="selected.set(null)">✕</button><div class="productart">@if(p.imageUrl){<img [src]="p.imageUrl" [alt]="name(p)">}@else{<span>✳</span><strong>TASSEATS</strong>}</div><h2>{{name(p)}}</h2><p>{{en()?p.descriptionEn:p.descriptionFr}}</p><p>{{p.stock}} {{en()?'in stock':'en stock'}}</p><p>{{money(p.priceCents)}}</p><button (click)="add(p.id);selected.set(null)">{{en()?'Add to cart':'Ajouter au panier'}}</button></section>}
@if(open()){<div class="overlay" (click)="open.set(false)"></div><aside class="drawer" role="dialog" aria-label="Panier"><div class="sectionhead"><h2>{{en()?'Your cart':'Votre panier'}}</h2><button class="plain" (click)="open.set(false)">✕</button></div>
@if(!lines().length){<p>{{en()?'Your cart is empty.':'Votre panier est vide.'}}</p><button (click)="open.set(false)">{{en()?'Continue shopping':'Continuer mes achats'}}</button>}
@for(l of lines();track l.p.id){<div class="line"><div><strong>{{name(l.p)}}</strong><p>{{money(l.p.priceCents*l.qty)}}</p><div class="quantity"><button (click)="change(l.p.id,-1)">−</button><span>{{l.qty}}</span><button (click)="change(l.p.id,1)" [disabled]="l.qty>=100 || l.qty>=l.p.stock">+</button></div></div><button class="plain" (click)="remove(l.p.id)">{{en()?'Remove':'Retirer'}}</button></div>}
<div class="subtotal"><strong>{{en()?'Subtotal':'Sous-total'}}</strong><strong>{{money(total())}}</strong></div><p>{{en()?'Shipping and checkout not available in this demo.':'Livraison et paiement indisponibles dans cette démo.'}}</p><button disabled>{{en()?'Checkout':'Commander'}}</button></aside>}
`})
class App {
 en=signal(false);products=signal<Product[]>([]);cart=signal<Line[]>(this.restore());error=signal(false);loading=signal(true);open=signal(false);selected=signal<Product|null>(null);
 lines=computed(()=>this.cart().flatMap(l=>{const p=this.products().find(p=>p.id===l.id);return p?[{p,qty:l.qty}]:[]}));
 total=computed(()=>this.lines().reduce((s,l)=>s+l.p.priceCents*l.qty,0));count=computed(()=>this.lines().reduce((s,l)=>s+l.qty,0));
 constructor(http:HttpClient){http.get<Product[]>('/api/products').subscribe({next:p=>{this.products.set(p);this.loading.set(false)},error:()=>{this.error.set(true);this.loading.set(false)}})}
 restore():Line[]{try{const v=JSON.parse(localStorage.getItem('tasseats-cart')||'[]');return Array.isArray(v)?v.filter(l=>Number.isSafeInteger(l?.id)&&Number.isInteger(l?.qty)&&l.qty>0&&l.qty<=100):[]}catch{return []}}
 save(c:Line[]){this.cart.set(c);try{localStorage.setItem('tasseats-cart',JSON.stringify(c))}catch{}}
 change(id:number,delta:number){const c=this.cart();const l=c.find(x=>x.id===id);const qty=Math.min(100,this.products().find(p=>p.id===id)?.stock||0,(l?.qty||0)+delta);this.save([...c.filter(x=>x.id!==id),...(qty>0?[{id,qty}]:[])])}
 add(id:number){this.change(id,1);this.open.set(true)}
 remove(id:number){this.save(this.cart().filter(l=>l.id!==id))}
 name(p:Product){return this.en()?p.nameEn:p.nameFr}
 money(c:number){return new Intl.NumberFormat(this.en()?'en-GB':'fr-FR',{style:'currency',currency:'EUR'}).format(c/100)}
}
bootstrapApplication(App,{providers:[provideHttpClient()]});
