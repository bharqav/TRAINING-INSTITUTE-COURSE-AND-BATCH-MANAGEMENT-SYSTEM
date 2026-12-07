import { Component, EventEmitter, Input, Output } from '@angular/core'; import { CommonModule } from '@angular/common'; import { FormsModule } from '@angular/forms'; import { DataStore, Entity, Field } from './models';
@Component({selector:'app-record-form',standalone:true,imports:[CommonModule,FormsModule],template:`<form #recordForm="ngForm" (ngSubmit)="submit(recordForm.valid)"><div class="form-grid"><label *ngFor="let f of fields"><span class="field-label">{{f.label}} <b *ngIf="f.required">*</b></span>
<select *ngIf="f.ref" [name]="f.key" [(ngModel)]="form[f.key]" [required]="!!f.required"><option [ngValue]="undefined">Select {{f.label | lowercase}}</option><option *ngFor="let option of data[f.ref]||[]" [ngValue]="option.id">{{label(option)}}</option></select>
<select *ngIf="f.options" [name]="f.key" [(ngModel)]="form[f.key]" [required]="!!f.required"><option *ngFor="let option of f.options" [value]="option">{{option}}</option></select>
<select *ngIf="f.type==='boolean'" [name]="f.key" [(ngModel)]="form[f.key]"><option [ngValue]="true">Active</option><option [ngValue]="false">Inactive</option></select>
<textarea *ngIf="f.type==='textarea'" [name]="f.key" [(ngModel)]="form[f.key]" maxlength="2000"></textarea>
<input *ngIf="!f.ref && !f.options && f.type!=='boolean' && f.type!=='textarea'" [name]="f.key" [(ngModel)]="form[f.key]" [type]="f.type||'text'" [required]="!!f.required" [attr.min]="f.type==='number'?(f.key==='fee'?0:1):null" [attr.step]="f.type==='number'?(f.key==='fee'?'0.01':'1'):null" [maxlength]="f.type==='email'?255:(f.key==='phone'?20:255)" [pattern]="f.type==='tel'?'[+0-9 ()-]{7,20}':f.type==='number'&&f.key!=='fee'?'[0-9]+':'.*'" [email]="f.type==='email'">
<small class="field-error" role="alert" *ngIf="recordForm.controls[f.key]?.invalid && (recordForm.controls[f.key]?.touched || recordForm.submitted)">{{message(recordForm.controls[f.key]?.errors)}}</small>
<small class="field-error" role="alert" *ngIf="blank(f) && (recordForm.controls[f.key]?.touched || recordForm.submitted)">Enter a value containing a non-space character.</small>
<small class="field-error" role="alert" *ngIf="f.key==='endDate' && invalidDates">End date must be on or after start date.</small>
</label></div><p class="form-note">Fields marked * are required.</p><div class="form-actions"><button type="button" class="secondary" (click)="cancel.emit()">Cancel</button><button class="primary" [disabled]="recordForm.invalid || invalidDates || hasBlank">Save record</button></div></form>`,styleUrls:['./app.css','./refinement.css'],styles:['.field-error{font-size:12px;color:#a43e2b;font-weight:500}.form-grid label .field-label{color:#43594d}.field-label b{color:#bf664d}']})
export class RecordFormComponent {
 @Input() fields:Field[]=[]; @Input() form:Entity={}; @Input() data:DataStore={}; @Input() label:(r:Entity)=>string=()=>''; @Output() saved=new EventEmitter<void>(); @Output() cancel=new EventEmitter<void>();
 get invalidDates(){return !!(this.form['startDate']&&this.form['endDate']&&this.form['endDate']<this.form['startDate']);}
 blank(f:Field){return !!(f.required && typeof this.form[f.key]==='string' && this.form[f.key].length && !this.form[f.key].trim());}
 get hasBlank(){return this.fields.some(f=>this.blank(f));}
 submit(valid:boolean|null){if(valid && !this.invalidDates && !this.hasBlank)this.saved.emit();}
 message(errors:any){if(errors?.required)return 'This field is required.';if(errors?.email)return 'Enter a valid email address.';if(errors?.pattern)return 'Enter a valid value in the required format.';if(errors?.min)return 'Enter a value within the allowed range.';if(errors?.maxlength)return 'This value is too long.';return 'Check this value.';}
}
