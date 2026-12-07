import { Component, Input } from '@angular/core';
@Component({selector:'app-status',standalone:true,template:'<span class="badge">{{value}}</span>',styles:['.badge{display:inline-block;border-radius:5px;background:#e7f2e9;color:#235b3c;padding:6px 10px;font-size:11px;font-weight:700}']})
export class StatusComponent { @Input() value=''; }
