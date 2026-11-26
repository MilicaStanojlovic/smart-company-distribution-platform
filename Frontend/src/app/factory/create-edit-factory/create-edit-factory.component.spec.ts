import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CreateEditFactoryComponent } from './create-edit-factory.component';

describe('CreateEditFactoryComponent', () => {
  let component: CreateEditFactoryComponent;
  let fixture: ComponentFixture<CreateEditFactoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CreateEditFactoryComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CreateEditFactoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
