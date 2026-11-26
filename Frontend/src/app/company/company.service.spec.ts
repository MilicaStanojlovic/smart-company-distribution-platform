import { TestBed } from '@angular/core/testing';
import { CompanyService } from './company.service';

describe('CompanyService', () => {
  let category: CompanyService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    category = TestBed.inject(CompanyService);
  });

  it('should be created', () => {
    expect(category).toBeTruthy();
  });
});
