import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { MyAsset } from '../../model/asset/my-asset.model';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-asset-card',
  templateUrl: './asset-card.component.html',
  styleUrls: ['./asset-card.component.css'],
  imports: [CommonModule, ButtonModule],
})
export class AssetCardComponent {
  @Input() asset!: MyAsset;
  @Output() selectedAssetId = new EventEmitter<number>();

  openTicket(asset: MyAsset) {
    this.selectedAssetId.emit(asset.id);
  }
}

